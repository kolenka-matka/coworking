package edu.rutmiit.demo.coworkinggrpcclient.publisher;

import edu.rutmiit.demo.coworkingevents.BookingEvent;
import edu.rutmiit.demo.coworkingevents.EventEnvelope;
import edu.rutmiit.demo.coworkingevents.RoutingKeys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class EnrichmentEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(EnrichmentEventPublisher.class);
    private static final String SOURCE = "coworking-grpc-client";

    private final RabbitTemplate rabbitTemplate;

    public EnrichmentEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishEnriched(BookingEvent.Enriched enrichedEvent) {
        try {
            EventEnvelope<BookingEvent> envelope = EventEnvelope.wrap(
                    enrichedEvent, SOURCE, RoutingKeys.BOOKING_ENRICHED);
            rabbitTemplate.convertAndSend(
                    RoutingKeys.EXCHANGE,
                    RoutingKeys.BOOKING_ENRICHED,
                    envelope);
            log.info("Событие отправлено: {} [bookingId={}, eventId={}]",
                    RoutingKeys.BOOKING_ENRICHED,
                    enrichedEvent.bookingId(),
                    envelope.metadata().eventId());
        } catch (Exception e) {
            log.error("Не удалось отправить событие {}: {}",
                    RoutingKeys.BOOKING_ENRICHED, e.getMessage());
        }
    }
}
