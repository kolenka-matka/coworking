package edu.rutmiit.demo.coworkingrest.graphql.types;

import java.time.OffsetDateTime;

public record CreateBookingInputGql(
        String workspaceId,
        String userName,
        OffsetDateTime startTime,
        OffsetDateTime endTime
) {}
