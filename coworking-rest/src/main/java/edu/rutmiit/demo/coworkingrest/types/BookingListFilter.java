package edu.rutmiit.demo.coworkingrest.types;

import java.time.Instant;

public record BookingListFilter(
        Long workspaceId,
        String workspaceType,
        Instant from,
        Instant to
) {
}
