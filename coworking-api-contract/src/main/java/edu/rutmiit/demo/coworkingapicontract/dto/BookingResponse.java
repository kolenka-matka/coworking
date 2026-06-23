package edu.rutmiit.demo.coworkingapicontract.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;
import java.time.Instant;

@Getter
@Builder
@EqualsAndHashCode(callSuper = false)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Relation(collectionRelation = "bookings", itemRelation = "booking")
@Schema(description = "Бронирование пространства")
public class BookingResponse extends RepresentationModel<BookingResponse> {

    @Schema(description = "Уникальный идентификатор брони", example = "1001")
    private final Long id;

    @Schema(description = "ID пространства", example = "1")
    private final Long workspaceId;

    @Schema(description = "Название пространства", example = "Переговорная «Меркурий»")
    private final String workspaceName;

    @Schema(description = "Имя арендатора", example = "Иван Петров")
    private final String userName;

    @Schema(description = "Начало брони (UTC)", example = "2026-03-12T10:00:00Z")
    private final Instant startTime;

    @Schema(description = "Окончание брони (UTC)", example = "2026-03-12T12:00:00Z")
    private final Instant endTime;

    @Schema(description = "Итоговая стоимость, руб.", example = "1500.0")
    private final Double totalPrice;

    @Schema(description = "Когда бронь была оформлена (UTC)", example = "2026-03-11T09:00:00Z")
    private final Instant createdAt;
}
