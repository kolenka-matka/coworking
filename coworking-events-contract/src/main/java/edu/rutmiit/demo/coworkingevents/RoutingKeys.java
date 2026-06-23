package edu.rutmiit.demo.coworkingevents;

public final class RoutingKeys {

    private RoutingKeys() {
    }

    public static final String EXCHANGE = "coworking.events";

    public static final String WORKSPACE_CREATED = "workspace.created";
    public static final String WORKSPACE_UPDATED = "workspace.updated";
    public static final String WORKSPACE_DELETED = "workspace.deleted";

    public static final String BOOKING_CREATED = "booking.created";
    public static final String BOOKING_CANCELLED = "booking.cancelled";
    public static final String BOOKING_ENRICHED = "booking.enriched";

    public static final String ALL_WORKSPACE_EVENTS = "workspace.*";
    public static final String ALL_BOOKING_EVENTS = "booking.*";
    public static final String ALL_EVENTS = "#";
}
