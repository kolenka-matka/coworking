package edu.rutmiit.demo.coworkingapicontract.dto;

import edu.rutmiit.demo.coworkingapicontract.dto.enums.WorkspaceStatus;
import edu.rutmiit.demo.coworkingapicontract.dto.enums.WorkspaceType;
import edu.rutmiit.demo.coworkingapicontract.validation.ValidWorkspaceType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Запрос на полное обновление пространства (PUT). Все обязательные поля должны присутствовать.")
public record UpdateWorkspaceRequest(

        @Schema(description = "Название пространства", example = "Переговорная «Меркурий»", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Название не может быть пустым")
        @Size(max = 100)
        String name,

        @Schema(description = "Тип пространства", example = "MEETING_ROOM", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Тип пространства обязателен")
        @ValidWorkspaceType
        WorkspaceType type,

        @Schema(description = "Расположение в здании", example = "3 этаж, зона B", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Расположение не может быть пустым")
        @Size(max = 200)
        String location,

        @Schema(description = "Вместимость, человек", example = "8", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Вместимость обязательна")
        @Min(1) @Max(500)
        Integer capacity,

        @Schema(description = "Стоимость аренды за час, руб.", example = "750.0", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Цена за час обязательна")
        @Positive
        Double pricePerHour,

        @Schema(description = "Статус пространства", example = "AVAILABLE", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Статус обязателен при полном обновлении")
        WorkspaceStatus status
) {}
