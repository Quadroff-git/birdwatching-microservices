package org.pileka.notification_service.messaging;

import lombok.RequiredArgsConstructor;
import org.pileka.notification_service.model.Notification;
import org.pileka.notification_service.model.Subscription;
import org.pileka.notification_service.store.NotificationRepository;
import org.pileka.notification_service.store.Subscriptions;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

import static org.springframework.data.mongodb.core.query.Criteria.where;

@Component
@RequiredArgsConstructor
public class SightingListener {
    private final Subscriptions subscriptions;
    private final NotificationRepository inbox;
    private final MongoOperations mongo;
    private final DeliveryDirectory directory;
    private final MailSender mail;

    @RabbitListener(queues = "${api.queue.name}")
    public void receive(SightingEvent event) {
        if (event.id() <= 0 || event.birdId() <= 0 || event.userId() <= 0
                || event.createdAt() == null || event.sightedAt() == null) {
            throw new IllegalArgumentException("Invalid sighting event");
        }
        var recipients = subscriptions.findByBirdIdAndCreatedAtLessThanEqual(event.birdId(), event.createdAt());
        if (recipients.isEmpty()) return;
        String bird = directory.getCommonName(event.birdId());
        RuntimeException failure = null;
        for (Subscription subscription : recipients) {
            try {
                deliver(event, bird, subscription.getUserId());
            } catch (RuntimeException ex) {
                // A failed address should not prevent delivery to the remaining subscribers.
                failure = ex;
            }
        }
        if (failure != null) throw failure;
    }

    private void deliver(SightingEvent event, String bird, long userId) {
        String id = userId + "-" + event.id();
        try {
            inbox.insert(new Notification(id, userId, bird, event, LocalDateTime.now(), false, false));
        } catch (DuplicateKeyException duplicate) {
            // RabbitMQ may redeliver an event after only some of the emails were sent.
            if (inbox.findById(id).orElseThrow().emailed()) return;
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("birds@birdwatching.test");
        message.setTo(directory.getEmailById(userId));
        message.setSubject("Новое наблюдение «" + bird.replaceAll("[\\r\\n]", " ") + "»");
        String location = event.location() == null ? "Место не указано"
                : "Координаты: " + event.location().latitude() + ", " + event.location().longitude();
        message.setText("В журнал добавили наблюдение №" + event.id() + ".\n\n" + bird + "\n"
                + event.sightedAt().atZone(ZoneOffset.UTC).withZoneSameInstant(ZoneId.of("Europe/Minsk"))
                    .format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")) + " (Минск)\n"
                + location + "\n\nВы подписаны на этот вид. Отписаться можно в разделе «Подписки».");
        mail.send(message);
        // Keep a concurrent read receipt intact.
        mongo.updateFirst(Query.query(where("id").is(id)), Update.update("emailed", true), Notification.class);
    }
}
