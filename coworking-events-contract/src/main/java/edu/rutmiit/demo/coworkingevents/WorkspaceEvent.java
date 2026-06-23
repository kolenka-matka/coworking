package edu.rutmiit.demo.coworkingevents;

public sealed interface WorkspaceEvent {

    record Created(
            Long workspaceId,
            String name,
            String workspaceType,
            String location,
            Integer capacity,
            String status
    ) implements WorkspaceEvent {}

    record Updated(
            Long workspaceId,
            String name,
            String workspaceType,
            String status,
            Double pricePerHour
    ) implements WorkspaceEvent {}

    record Deleted(
            Long workspaceId,
            String name,
            int cancelledBookingsCount
    ) implements WorkspaceEvent {}
}
