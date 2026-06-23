package edu.rutmiit.demo.coworkingapicontract.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import edu.rutmiit.demo.coworkingapicontract.dto.enums.WorkspaceStatus;
import edu.rutmiit.demo.coworkingapicontract.dto.enums.WorkspaceType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;
import java.time.LocalDateTime;

@Getter
@Builder
@EqualsAndHashCode(callSuper = false)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Relation(collectionRelation = "workspaces", itemRelation = "workspace")
@Schema(description = "Информация о рабочем пространстве")
public class WorkspaceResponse extends RepresentationModel<WorkspaceResponse> {

    @Schema(description = "Уникальный идентификатор", example = "1")
    private final Long id;

    @Schema(description = "Название пространства", example = "Переговорная «Меркурий»")
    private final String name;

    @Schema(description = "Тип пространства", example = "MEETING_ROOM")
    private final WorkspaceType type;

    @Schema(description = "Расположение в здании", example = "3 этаж, зона B")
    private final String location;

    @Schema(description = "Вместимость, человек", example = "8")
    private final Integer capacity;

    @Schema(description = "Стоимость аренды за час, руб.", example = "750.0")
    private final Double pricePerHour;

    @Schema(description = "Статус пространства", example = "AVAILABLE")
    private final WorkspaceStatus status;

    @Schema(description = "Время последнего бронирования", example = "2026-03-12T10:30:00")
    private final LocalDateTime lastBookedAt;

    @Schema(description = "Дата создания записи")
    private final LocalDateTime createdAt;
}
