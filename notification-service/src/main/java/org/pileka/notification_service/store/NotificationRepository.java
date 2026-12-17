package org.pileka.notification_service.store;

import org.pileka.notification_service.model.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface NotificationRepository extends MongoRepository<Notification, String> {
    Page<Notification> findByUserId(long userId, Pageable page);
    long countByUserIdAndReadFalse(long userId);
}
