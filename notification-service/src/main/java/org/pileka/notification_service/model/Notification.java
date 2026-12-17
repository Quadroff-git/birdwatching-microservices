package org.pileka.notification_service.model;

import org.pileka.notification_service.messaging.SightingEvent;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document("notifications")
public record Notification(@Id String id, long userId, String birdName, SightingEvent sighting,
                           LocalDateTime createdAt, boolean read, boolean emailed) {}
