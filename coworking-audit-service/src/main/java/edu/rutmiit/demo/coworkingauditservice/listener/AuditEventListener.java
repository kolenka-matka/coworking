package edu.rutmiit.demo.coworkingauditservice.listener;

import edu.rutmiit.demo.coworkingauditservice.config.RabbitMQConfig;
import edu.rutmiit.demo.coworkingauditservice.model.AuditEntry;
import edu.rutmiit.demo.coworkingauditservice.storage.AuditStorage;
import edu.rutmiit.demo.coworkingevents.BookingEvent;
import edu.rutmiit.demo.coworkingevents.EventMetadata;
import edu.rutmiit.demo.coworkingevents.RoutingKeys;
import edu.rutmiit.demo.coworkingevents.WorkspaceEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;

@Component
public class AuditEventListener {

    private static final Logger log = LoggerFactory.getLogger(AuditEventListener.class);

    private final AuditStorage auditStorage;
    private final JsonMapper jsonMapper;

    public AuditEventListener(AuditStorage auditStorage, JsonMapper jsonMapper) {
        this.auditStorage = auditStorage;
        this.jsonMapper = jsonMapper;
    }

    @RabbitListener(queues = RabbitMQConfig.AUDIT_QUEUE, messageConverter = "")
    public void handleEvent(Message message) {
        try {
            byte[] body = message.getBody();
            JsonNode root = jsonMapper.readTree(body);

            JsonNode metaNode = root.get("metadata");
            EventMetadata metadata = jsonMapper.treeToValue(metaNode, EventMetadata.class);

            if (auditStorage.isDuplicate(metadata.eventId())) {
                log.warn("Дубликат события пропущен: eventId={}", metadata.eventId());
                return;
            }

            JsonNode payloadNode = root.get("payload");
            String description = buildDescription(metadata.eventType(), payloadNode);

            AuditEntry entry = auditStorage.save(new AuditEntry(
                    0,
                    metadata.eventId(),
                    metadata.eventType(),
                    metadata.source(),
                    metadata.timestamp(),
                    Instant.now(),
                    description
            ));

            log.info("[AUDIT #{}] {} | {}", entry.sequenceNumber(), metadata.eventType(), description);

        } catch (Exception e) {
            log.error("Ошибка обработки события: {}", e.getMessage(), e);
            throw new RuntimeException("Не удалось обработать событие", e);
        }
    }

    private String buildDescription(String eventType, JsonNode payloadNode) throws Exception {
        return switch (eventType) {
            case RoutingKeys.WORKSPACE_CREATED -> {
                WorkspaceEvent.Created e = jsonMapper.treeToValue(payloadNode, WorkspaceEvent.Created.class);
                yield String.format("Создано пространство id=%d «%s» (%s), вместимость %d, %s, статус %s",
                        e.workspaceId(), e.name(), e.workspaceType(), e.capacity(), e.location(), e.status());
            }
            case RoutingKeys.WORKSPACE_UPDATED -> {
                WorkspaceEvent.Updated e = jsonMapper.treeToValue(payloadNode, WorkspaceEvent.Updated.class);
                yield String.format("Обновлено пространство id=%d «%s» (%s), статус %s, цена/час: %s",
                        e.workspaceId(), e.name(), e.workspaceType(), e.status(),
                        e.pricePerHour() != null ? e.pricePerHour() : "—");
            }
            case RoutingKeys.WORKSPACE_DELETED -> {
                WorkspaceEvent.Deleted e = jsonMapper.treeToValue(payloadNode, WorkspaceEvent.Deleted.class);
                yield String.format("Удалено пространство id=%d «%s», отменено броней: %d",
                        e.workspaceId(), e.name(), e.cancelledBookingsCount());
            }
            case RoutingKeys.BOOKING_CREATED -> {
                BookingEvent.Created e = jsonMapper.treeToValue(payloadNode, BookingEvent.Created.class);
                yield String.format("Новая бронь id=%d, пространство id=%d «%s», арендатор «%s», с %s по %s, стоимость %s",
                        e.bookingId(), e.workspaceId(), e.workspaceName(), e.userName(),
                        e.startTime(), e.endTime(), e.totalPrice());
            }
            case RoutingKeys.BOOKING_CANCELLED -> {
                BookingEvent.Cancelled e = jsonMapper.treeToValue(payloadNode, BookingEvent.Cancelled.class);
                yield String.format("Отменена бронь id=%d (пространство id=%d)", e.bookingId(), e.workspaceId());
            }
            case RoutingKeys.BOOKING_ENRICHED -> {
                BookingEvent.Enriched e = jsonMapper.treeToValue(payloadNode, BookingEvent.Enriched.class);
                yield String.format("Бронь id=%d «%s» обогащена: динамическая цена %s, спрос %s, балл %s, категория %s",
                        e.bookingId(), e.workspaceName(), e.dynamicPrice(), e.demandLevel(),
                        e.recommendationScore(), e.priceCategory());
            }
            default -> "Неизвестное событие: " + eventType;
        };
    }
}
