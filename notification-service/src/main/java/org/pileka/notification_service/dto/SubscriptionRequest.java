package org.pileka.notification_service.dto;

import jakarta.validation.constraints.Positive;

public record SubscriptionRequest(@Positive Long userId, @Positive long birdId) {}
