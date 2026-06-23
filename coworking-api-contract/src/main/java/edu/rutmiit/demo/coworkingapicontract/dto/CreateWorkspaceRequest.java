package edu.rutmiit.demo.coworkingapicontract.dto;

import edu.rutmiit.demo.coworkingapicontract.dto.enums.WorkspaceType;
import edu.rutmiit.demo.coworkingapicontract.validation.ValidWorkspaceType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Запрос на создание нового рабочего пространства")
public record CreateWorkspaceRequest(

        @Schema(description = "Название пространства", example = "Переговорная «Меркурий»", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Название не может быть пустым")
        @Size(max = 100, message = "Название не может превышать 100 символов")
        String name,

        @Schema(description = "Тип пространства", example = "MEETING_ROOM", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Тип пространства обязателен")
        @ValidWorkspaceType
        WorkspaceType type,

        @Schema(description = "Расположение в здании", example = "3 этаж, зона B", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Расположение не может быть пустым")
        @Size(max = 200, message = "Расположение не может превышать 200 символов")
        String location,

        @Schema(description = "Вместимость, человек", example = "8", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Вместимость обязательна")
        @Min(value = 1, message = "Вместимость не менее 1 человека")
        @Max(value = 500, message = "Вместимость не может превышать 500")
        Integer capacity,

        @Schema(description = "Стоимость аренды за час, руб.", example = "750.0", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Цена за час обязательна")
        @Positive(message = "Цена должна быть положительной")
        Double pricePerHour
) {}
