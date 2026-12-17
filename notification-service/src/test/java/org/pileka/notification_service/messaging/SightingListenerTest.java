package org.pileka.notification_service.messaging;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.pileka.notification_service.model.Notification;
import org.pileka.notification_service.model.Subscription;
import org.pileka.notification_service.store.NotificationRepository;
import org.pileka.notification_service.store.Subscriptions;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.mail.MailSender;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class SightingListenerTest {
    private final Subscriptions subs = mock(Subscriptions.class);
    private final NotificationRepository inbox = mock(NotificationRepository.class);
    private final DeliveryDirectory directory = mock(DeliveryDirectory.class);
    private final MongoOperations mongo = mock(MongoOperations.class);
    private final MailSender mail = mock(MailSender.class);
    private final SightingListener listener = new SightingListener(subs, inbox, mongo, directory, mail);
    private final LocalDateTime created = LocalDateTime.of(2026,1,1,10,0);
    private final SightingEvent event = new SightingEvent(30,21,5,created.minusDays(1),null,created);

    @BeforeEach
    void catalog() {
        when(directory.getCommonName(21)).thenReturn("Great tit");
        when(directory.getEmailById(7)).thenReturn("a@example.test");
        when(directory.getEmailById(8)).thenReturn("b@example.test");
    }

    @Test
    void noSubscribersDoesNotCallAnyExternalService() {
        listener.receive(event);
        verify(subs).findByBirdIdAndCreatedAtLessThanEqual(21,created);
        verifyNoInteractions(directory, mail, inbox);
    }

    @Test
    void malformedEventNeverReachesDatabase() {
        assertThatThrownBy(() -> listener.receive(new SightingEvent(1,0,9,created,null,created)))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(subs, inbox);
    }

    @Test
    void failureOfOneRecipientDoesNotBlockOthersAndIsRetried() {
        when(subs.findByBirdIdAndCreatedAtLessThanEqual(21,created))
                .thenReturn(List.of(new Subscription(1L,7L,21L,created), new Subscription(2L,8L,21L,created)));
        doThrow(new MailSendException("offline")).doNothing().when(mail).send(any(SimpleMailMessage.class));
        assertThatThrownBy(() -> listener.receive(event)).isInstanceOf(MailSendException.class);
        verify(mail,times(2)).send(any(SimpleMailMessage.class));
        verify(inbox,times(2)).insert(any(Notification.class));
    }

    @Test
    void duplicateDoesNotResendSuccessfulEmail() {
        when(subs.findByBirdIdAndCreatedAtLessThanEqual(21,created)).thenReturn(List.of(new Subscription(1L,7L,21L,created)));
        when(inbox.insert(any(Notification.class))).thenThrow(new DuplicateKeyException("duplicate"));
        when(inbox.findById("7-30")).thenReturn(Optional.of(new Notification("7-30",7,"Great tit",event,created,true,true)));
        listener.receive(event);
        verifyNoInteractions(mail, mongo);
    }

    @Test
    void pendingEmailResumesWithoutCreatingAnotherInboxItem() {
        when(subs.findByBirdIdAndCreatedAtLessThanEqual(21,created)).thenReturn(List.of(new Subscription(1L,7L,21L,created)));
        when(inbox.insert(any(Notification.class))).thenThrow(new DuplicateKeyException("duplicate"));
        when(inbox.findById("7-30")).thenReturn(Optional.of(new Notification("7-30",7,"Great tit",event,created,true,false)));
        listener.receive(event);
        verify(mail).send(argThat((SimpleMailMessage m) -> m.getSubject().contains("Great tit")
                && m.getTo()[0].equals("a@example.test") && m.getText().contains("№30")));
    }
}
