package edu.rutmiit.demo.coworkingevents;

import java.time.Instant;

public sealed interface BookingEvent {

    record Created(
            Long bookingId,
            Long workspaceId,
            String workspaceName,
            String userName,
            Instant startTime,
            Instant endTime,
            Double totalPrice
    ) implements BookingEvent {}

    record Cancelled(
            Long bookingId,
            Long workspaceId
    ) implements BookingEvent {}

    record Enriched(
            Long bookingId,
            String workspaceName,
            Double dynamicPrice,
            String demandLevel,
            Double recommendationScore,
            String priceCategory
    ) implements BookingEvent {}
}
