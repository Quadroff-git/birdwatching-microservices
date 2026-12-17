package org.pileka.notification_service.store;

import org.pileka.notification_service.model.Subscription;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface Subscriptions extends MongoRepository<Subscription, Long> {
    List<Subscription> findByBirdIdAndCreatedAtLessThanEqual(long birdId, LocalDateTime createdAt);
}
