package edu.rutmiit.demo.coworkingrest.event;

import edu.rutmiit.demo.coworkingapicontract.dto.BookingResponse;
import edu.rutmiit.demo.coworkingevents.BookingEvent;
import edu.rutmiit.demo.coworkingevents.EventEnvelope;
import edu.rutmiit.demo.coworkingevents.RoutingKeys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class BookingEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(BookingEventPublisher.class);
    private static final String SOURCE = "coworking-rest";

    private final RabbitTemplate rabbitTemplate;

    public BookingEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishCreated(BookingResponse b) {
        var event = new BookingEvent.Created(
                b.getId(), b.getWorkspaceId(), b.getWorkspaceName(),
                b.getUserName(), b.getStartTime(), b.getEndTime(), b.getTotalPrice()
        );
        send(RoutingKeys.BOOKING_CREATED, event);
    }

    public void publishCancelled(BookingResponse b) {
        var event = new BookingEvent.Cancelled(b.getId(), b.getWorkspaceId());
        send(RoutingKeys.BOOKING_CANCELLED, event);
    }

    private void send(String routingKey, BookingEvent event) {
        try {
            EventEnvelope<BookingEvent> envelope = EventEnvelope.wrap(event, SOURCE, routingKey);
            rabbitTemplate.convertAndSend(RoutingKeys.EXCHANGE, routingKey, envelope);
            log.info("Событие отправлено: {} [eventId={}]", routingKey, envelope.metadata().eventId());
        } catch (Exception e) {
            log.error("Не удалось отправить событие {}: {}", routingKey, e.getMessage());
        }
    }
}
