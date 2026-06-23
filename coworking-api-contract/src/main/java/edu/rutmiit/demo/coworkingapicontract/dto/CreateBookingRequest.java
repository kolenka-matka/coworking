package edu.rutmiit.demo.coworkingapicontract.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;

@Schema(description = "Запрос на создание брони пространства")
public record CreateBookingRequest(

        @Schema(description = "ID пространства", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "ID пространства обязателен")
        Long workspaceId,

        @Schema(description = "Имя арендатора", example = "Иван Петров", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Имя арендатора обязательно")
        @Size(max = 120)
        String userName,

        @Schema(description = "Начало брони (UTC)", example = "2026-03-12T10:00:00Z", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Время начала обязательно")
        Instant startTime,

        @Schema(description = "Окончание брони (UTC)", example = "2026-03-12T12:00:00Z", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Время окончания обязательно")
        Instant endTime
) {}
