package org.pileka.notification_service.messaging;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.amqp.rabbit.retry.RepublishMessageRecoverer;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class QueueConfig {
    @Bean
    Queue sightings(@Value("${api.queue.name}") String name) {
        return new Queue(name);
    }

    @Bean
    Queue failedSightings(@Value("${api.queue.name}") String name) {
        return new Queue(name + ".failed");
    }

    @Bean
    RepublishMessageRecoverer failedDelivery(AmqpTemplate template, @Value("${api.queue.name}") String name) {
        return new RepublishMessageRecoverer(template, "", name + ".failed");
    }

    @Bean
    MessageConverter json() {
        return new JacksonJsonMessageConverter();
    }
}
