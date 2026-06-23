package edu.rutmiit.demo.coworkingnotificationservice.listener;

import edu.rutmiit.demo.coworkingevents.BookingEvent;
import edu.rutmiit.demo.coworkingevents.EventMetadata;
import edu.rutmiit.demo.coworkingevents.WorkspaceEvent;
import edu.rutmiit.demo.coworkingnotificationservice.websocket.NotificationWebSocketHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class EventNotificationListener {

    private static final Logger log = LoggerFactory.getLogger(EventNotificationListener.class);

    private final NotificationWebSocketHandler webSocketHandler;
    private final JsonMapper jsonMapper;

    private final Set<String> processedEventIds = ConcurrentHashMap.newKeySet();

    public EventNotificationListener(NotificationWebSocketHandler webSocketHandler,
                                     JsonMapper jsonMapper) {
        this.webSocketHandler = webSocketHandler;
        this.jsonMapper = jsonMapper;
    }

    @RabbitListener(queues = "q.notifications.all", messageConverter = "")
    public void handleEvent(Message message) {
        try {
            byte[] body = message.getBody();
            JsonNode root = jsonMapper.readTree(body);

            JsonNode metaNode = root.get("metadata");
            EventMetadata metadata = jsonMapper.treeToValue(metaNode, EventMetadata.class);

            if (!processedEventIds.add(metadata.eventId())) {
                log.warn("Дубликат уведомления пропущен: eventId={}", metadata.eventId());
                return;
            }

            JsonNode payloadNode = root.get("payload");
            String title = buildTitle(metadata.eventType());
            String description = buildDescription(metadata.eventType(), payloadNode);
            String level = resolveLevel(metadata.eventType());

            String notificationJson = jsonMapper.writeValueAsString(
                    new NotificationPayload(
                            "NOTIFICATION",
                            metadata.eventId(),
                            metadata.eventType(),
                            title,
                            description,
                            level,
                            metadata.source(),
                            metadata.timestamp().toString(),
                            Instant.now().toString()
                    )
            );

            webSocketHandler.broadcast(notificationJson);

            log.info("[NOTIFY] {} | {} (клиентов: {})",
                    metadata.eventType(), description, webSocketHandler.getActiveConnectionCount());

        } catch (Exception e) {
            log.error("Ошибка обработки события для уведомлений: {}", e.getMessage(), e);
            throw new RuntimeException("Не удалось обработать событие", e);
        }
    }

    private String buildTitle(String eventType) {
        return switch (eventType) {
            case "workspace.created" -> "Новое пространство";
            case "workspace.updated" -> "Пространство обновлено";
            case "workspace.deleted" -> "Пространство удалено";
            case "booking.created"   -> "Новая бронь";
            case "booking.cancelled" -> "Бронь отменена";
            case "booking.enriched"  -> "Аналитика брони";
            default                  -> "Событие: " + eventType;
        };
    }

    private String buildDescription(String eventType, JsonNode payload) {
        try {
            return switch (eventType) {
                case "workspace.created" -> {
                    WorkspaceEvent.Created e = jsonMapper.treeToValue(payload, WorkspaceEvent.Created.class);
                    yield "Создано пространство «%s» (%s), вместимость %d".formatted(
                            e.name(), e.workspaceType(), e.capacity());
                }
                case "workspace.updated" -> {
                    WorkspaceEvent.Updated e = jsonMapper.treeToValue(payload, WorkspaceEvent.Updated.class);
                    yield "Обновлено пространство id=%d «%s», статус %s".formatted(
                            e.workspaceId(), e.name(), e.status());
                }
                case "workspace.deleted" -> {
                    WorkspaceEvent.Deleted e = jsonMapper.treeToValue(payload, WorkspaceEvent.Deleted.class);
                    yield "Удалено пространство id=%d «%s»".formatted(e.workspaceId(), e.name());
                }
                case "booking.created" -> {
                    BookingEvent.Created e = jsonMapper.treeToValue(payload, BookingEvent.Created.class);
                    yield "Новая бронь id=%d, пространство «%s», арендатор «%s»".formatted(
                            e.bookingId(), e.workspaceName(), e.userName());
                }
                case "booking.cancelled" -> {
                    BookingEvent.Cancelled e = jsonMapper.treeToValue(payload, BookingEvent.Cancelled.class);
                    yield "Отменена бронь id=%d".formatted(e.bookingId());
                }
                case "booking.enriched" -> {
                    BookingEvent.Enriched e = jsonMapper.treeToValue(payload, BookingEvent.Enriched.class);
                    yield "Бронь id=%d «%s»: цена %.1f, спрос %s, категория %s".formatted(
                            e.bookingId(), e.workspaceName(), e.dynamicPrice(),
                            e.demandLevel(), e.priceCategory());
                }
                default -> "Неизвестное событие: " + eventType;
            };
        } catch (Exception e) {
            return "Событие " + eventType + " (ошибка парсинга)";
        }
    }

    private String resolveLevel(String eventType) {
        return switch (eventType) {
            case "workspace.deleted", "booking.cancelled" -> "warning";
            case "booking.enriched"                       -> "info";
            default                                       -> "success";
        };
    }

    record NotificationPayload(
            String type,
            String eventId,
            String eventType,
            String title,
            String description,
            String level,
            String source,
            String eventTimestamp,
            String receivedAt
    ) {}
}
