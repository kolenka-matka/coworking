package edu.rutmiit.demo.coworkinggrpcserver.service;

import edu.rutmiit.demo.coworking.grpc.AnalyzeBookingRequest;
import edu.rutmiit.demo.coworking.grpc.BookingAnalysisResponse;
import edu.rutmiit.demo.coworking.grpc.WorkspaceAnalyticsGrpc;
import io.grpc.stub.StreamObserver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WorkspaceAnalyticsServiceImpl extends WorkspaceAnalyticsGrpc.WorkspaceAnalyticsImplBase {

    private static final Logger log = LoggerFactory.getLogger(WorkspaceAnalyticsServiceImpl.class);

    @Override
    public void analyzeBooking(AnalyzeBookingRequest request,
                               StreamObserver<BookingAnalysisResponse> responseObserver) {

        log.info("gRPC запрос: анализ брони id={} пространство «{}» (цена: {}, минут: {})",
                request.getBookingId(), request.getWorkspaceName(),
                request.getTotalPrice(), request.getDurationMinutes());

        String demand = classifyDemand(request.getDurationMinutes());
        double dynamicPrice = calculateDynamicPrice(request.getTotalPrice(), demand);
        double score = calculateRecommendationScore(request.getDurationMinutes(), request.getTotalPrice());
        String category = classifyPriceCategory(dynamicPrice);

        BookingAnalysisResponse response = BookingAnalysisResponse.newBuilder()
                .setBookingId(request.getBookingId())
                .setDynamicPrice(dynamicPrice)
                .setDemandLevel(demand)
                .setRecommendationScore(score)
                .setPriceCategory(category)
                .build();

        log.info("gRPC ответ: бронь id={}, динамическая цена={}, спрос={}, балл={}, категория={}",
                response.getBookingId(), dynamicPrice, demand, score, category);

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    private String classifyDemand(long durationMinutes) {
        if (durationMinutes >= 480) return "HIGH";
        if (durationMinutes >= 120) return "MEDIUM";
        return "LOW";
    }

    private double calculateDynamicPrice(double basePrice, String demand) {
        double multiplier = switch (demand) {
            case "HIGH" -> 1.3;
            case "MEDIUM" -> 1.1;
            default -> 1.0;
        };
        return Math.round(basePrice * multiplier * 100.0) / 100.0;
    }

    private double calculateRecommendationScore(long durationMinutes, double price) {
        double base = 7.0;
        if (durationMinutes >= 240) base += 1.0;
        if (price > 0 && price < 1000) base += 1.0;
        return Math.min(base, 10.0);
    }

    private String classifyPriceCategory(double dynamicPrice) {
        if (dynamicPrice < 500) return "CHEAP";
        if (dynamicPrice < 2000) return "STANDARD";
        return "PREMIUM";
    }
}
