package edu.rutmiit.demo.coworkingapicontract.dto;

import edu.rutmiit.demo.coworkingapicontract.dto.enums.WorkspaceStatus;
import edu.rutmiit.demo.coworkingapicontract.dto.enums.WorkspaceType;
import edu.rutmiit.demo.coworkingapicontract.validation.ValidWorkspaceType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Запрос на частичное обновление пространства (PATCH). Передавайте только изменяемые поля; null = не трогать.")
public record PatchWorkspaceRequest(

        @Schema(description = "Новое название", example = "Переговорная «Венера»")
        @Size(max = 100)
        String name,

        @Schema(description = "Новый тип", example = "PRIVATE_OFFICE")
        @ValidWorkspaceType
        WorkspaceType type,

        @Schema(description = "Новое расположение", example = "5 этаж, зона A")
        @Size(max = 200)
        String location,

        @Schema(description = "Новая вместимость", example = "4")
        @Min(1) @Max(500)
        Integer capacity,

        @Schema(description = "Новая цена за час, руб.", example = "1200.0")
        @Positive
        Double pricePerHour,

        @Schema(description = "Новый статус", example = "MAINTENANCE")
        WorkspaceStatus status
) {}
