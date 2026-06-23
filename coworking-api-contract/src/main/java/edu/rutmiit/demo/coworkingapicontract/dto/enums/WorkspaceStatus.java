package edu.rutmiit.demo.coworkingapicontract.dto.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Статус рабочего пространства")
public enum WorkspaceStatus {
    @Schema(description = "Свободно и доступно для брони")
    AVAILABLE,
    @Schema(description = "Занято (есть активная бронь)")
    OCCUPIED,
    @Schema(description = "На обслуживании, временно недоступно")
    MAINTENANCE
}
