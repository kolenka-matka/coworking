package edu.rutmiit.demo.coworkinggrpcclient.listener;

import edu.rutmiit.demo.coworking.grpc.AnalyzeBookingRequest;
import edu.rutmiit.demo.coworking.grpc.BookingAnalysisResponse;
import edu.rutmiit.demo.coworking.grpc.WorkspaceAnalyticsGrpc;
import edu.rutmiit.demo.coworkingevents.BookingEvent;
import edu.rutmiit.demo.coworkingevents.EventMetadata;
import edu.rutmiit.demo.coworkinggrpcclient.publisher.EnrichmentEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.time.Instant;

@Component
public class BookingCreatedListener {

    private static final Logger log = LoggerFactory.getLogger(BookingCreatedListener.class);

    private final WorkspaceAnalyticsGrpc.WorkspaceAnalyticsBlockingStub analyticsStub;
    private final EnrichmentEventPublisher enrichmentPublisher;
    private final JsonMapper jsonMapper;

    public BookingCreatedListener(WorkspaceAnalyticsGrpc.WorkspaceAnalyticsBlockingStub analyticsStub,
                                  EnrichmentEventPublisher enrichmentPublisher,
                                  JsonMapper jsonMapper) {
        this.analyticsStub = analyticsStub;
        this.enrichmentPublisher = enrichmentPublisher;
        this.jsonMapper = jsonMapper;
    }

    @RabbitListener(queues = "q.enrichment.booking-created", messageConverter = "")
    public void handleBookingCreated(Message message) {
        try {
            byte[] body = message.getBody();
            JsonNode root = jsonMapper.readTree(body);

            JsonNode metaNode = root.get("metadata");
            EventMetadata metadata = jsonMapper.treeToValue(metaNode, EventMetadata.class);

            JsonNode payloadNode = root.get("payload");
            BookingEvent.Created bookingCreated = jsonMapper.treeToValue(payloadNode, BookingEvent.Created.class);

            log.info("Получено событие booking.created: bookingId={}, пространство «{}» [eventId={}]",
                    bookingCreated.bookingId(), bookingCreated.workspaceName(), metadata.eventId());

            long durationMinutes = 0;
            if (bookingCreated.startTime() != null && bookingCreated.endTime() != null) {
                durationMinutes = Duration.between(bookingCreated.startTime(), bookingCreated.endTime()).toMinutes();
            }

            AnalyzeBookingRequest grpcRequest = AnalyzeBookingRequest.newBuilder()
                    .setBookingId(bookingCreated.bookingId())
                    .setWorkspaceId(bookingCreated.workspaceId() != null ? bookingCreated.workspaceId() : 0)
                    .setWorkspaceName(bookingCreated.workspaceName() != null ? bookingCreated.workspaceName() : "")
                    .setTotalPrice(bookingCreated.totalPrice() != null ? bookingCreated.totalPrice() : 0)
                    .setDurationMinutes(durationMinutes)
                    .setUserName(bookingCreated.userName() != null ? bookingCreated.userName() : "")
                    .build();

            log.info("Вызов gRPC: WorkspaceAnalytics.AnalyzeBooking(bookingId={})", bookingCreated.bookingId());
            BookingAnalysisResponse grpcResponse = analyticsStub.analyzeBooking(grpcRequest);

            log.info("gRPC ответ получен: bookingId={}, цена={}, спрос={}, балл={}, категория={}",
                    grpcResponse.getBookingId(),
                    grpcResponse.getDynamicPrice(),
                    grpcResponse.getDemandLevel(),
                    grpcResponse.getRecommendationScore(),
                    grpcResponse.getPriceCategory());

            BookingEvent.Enriched enrichedEvent = new BookingEvent.Enriched(
                    grpcResponse.getBookingId(),
                    bookingCreated.workspaceName(),
                    grpcResponse.getDynamicPrice(),
                    grpcResponse.getDemandLevel(),
                    grpcResponse.getRecommendationScore(),
                    grpcResponse.getPriceCategory()
            );

            enrichmentPublisher.publishEnriched(enrichedEvent);

            log.info("Бронь обогащена: bookingId={} → booking.enriched отправлено", bookingCreated.bookingId());

        } catch (io.grpc.StatusRuntimeException e) {
            log.error("gRPC ошибка при обогащении брони: {} ({})",
                    e.getStatus().getDescription(), e.getStatus().getCode());
            throw new RuntimeException("gRPC-вызов завершился ошибкой", e);
        } catch (Exception e) {
            log.error("Ошибка обработки события booking.created: {}", e.getMessage(), e);
            throw new RuntimeException("Не удалось обработать событие booking.created", e);
        }
    }
}
