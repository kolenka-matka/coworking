package edu.rutmiit.demo.coworkingapicontract.dto.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Типы арендуемых пространств в коворкинге")
public enum WorkspaceType {
    @Schema(description = "Отдельное рабочее место (стол)")
    DESK,

    @Schema(description = "Переговорная комната")
    MEETING_ROOM,

    @Schema(description = "Отдельный кабинет / приватный офис")
    PRIVATE_OFFICE,

    @Schema(description = "Зал для мероприятий")
    EVENT_HALL
}
