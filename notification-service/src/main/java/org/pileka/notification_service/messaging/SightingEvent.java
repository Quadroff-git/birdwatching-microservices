package org.pileka.notification_service.messaging;

import java.time.LocalDateTime;

/** Wire format of the sighting-service JSON event. */
public record SightingEvent(long id, long birdId, long userId, LocalDateTime sightedAt,
                            Location location, LocalDateTime createdAt) {
    public record Location(double latitude, double longitude) {}
}
