package org.pileka.notification_service.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Data
public class SubscriptionFilter {
    @Positive private Long userId;
    @Positive private Long birdId;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime createdAfter;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime createdBefore;

    @AssertTrue(message = "createdAfter must not exceed createdBefore")
    public boolean isRangeValid() {
        return createdAfter == null || createdBefore == null || !createdAfter.isAfter(createdBefore);
    }
}
