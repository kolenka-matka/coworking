package edu.rutmiit.demo.coworkingrest.graphql.types;

import java.time.OffsetDateTime;

public record BookingFilterGql(
        String workspaceId,
        String workspaceType,
        OffsetDateTime from,
        OffsetDateTime to
) {}
