package edu.rutmiit.demo.coworkingrest.event;

import edu.rutmiit.demo.coworkingapicontract.dto.WorkspaceResponse;
import edu.rutmiit.demo.coworkingevents.EventEnvelope;
import edu.rutmiit.demo.coworkingevents.RoutingKeys;
import edu.rutmiit.demo.coworkingevents.WorkspaceEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class WorkspaceEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(WorkspaceEventPublisher.class);
    private static final String SOURCE = "coworking-rest";

    private final RabbitTemplate rabbitTemplate;

    public WorkspaceEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishCreated(WorkspaceResponse w) {
        var event = new WorkspaceEvent.Created(
                w.getId(), w.getName(),
                w.getType() != null ? w.getType().name() : null,
                w.getLocation(), w.getCapacity(),
                w.getStatus() != null ? w.getStatus().name() : null
        );
        send(RoutingKeys.WORKSPACE_CREATED, event);
    }

    public void publishUpdated(WorkspaceResponse w) {
        var event = new WorkspaceEvent.Updated(
                w.getId(), w.getName(),
                w.getType() != null ? w.getType().name() : null,
                w.getStatus() != null ? w.getStatus().name() : null,
                w.getPricePerHour()
        );
        send(RoutingKeys.WORKSPACE_UPDATED, event);
    }

    public void publishDeleted(WorkspaceResponse w, int cancelledBookingsCount) {
        var event = new WorkspaceEvent.Deleted(w.getId(), w.getName(), cancelledBookingsCount);
        send(RoutingKeys.WORKSPACE_DELETED, event);
    }

    private void send(String routingKey, WorkspaceEvent event) {
        try {
            EventEnvelope<WorkspaceEvent> envelope = EventEnvelope.wrap(event, SOURCE, routingKey);
            rabbitTemplate.convertAndSend(RoutingKeys.EXCHANGE, routingKey, envelope);
            log.info("Событие отправлено: {} [eventId={}]", routingKey, envelope.metadata().eventId());
        } catch (Exception e) {
            log.error("Не удалось отправить событие {}: {}", routingKey, e.getMessage());
        }
    }
}
