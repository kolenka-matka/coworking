package edu.rutmiit.demo.coworkingapicontract.endpoints;

import edu.rutmiit.demo.coworkingapicontract.config.CoworkingApiContractConfig;
import edu.rutmiit.demo.coworkingapicontract.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Workspaces", description = "Управление рабочими пространствами коворкинга")
@RequestMapping(value = "/api/workspaces", produces = MediaType.APPLICATION_JSON_VALUE)
public interface WorkspaceApi {

    @Operation(summary = "Список пространств", security = @SecurityRequirement(name = CoworkingApiContractConfig.SECURITY_SCHEME_BEARER))
    @ApiResponse(responseCode = "200", description = "Постраничный список пространств")
    @GetMapping
    PagedModel<EntityModel<WorkspaceResponse>> getAllWorkspaces(
            @Parameter(description = "Номер страницы", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "20") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Фильтр по типу") @RequestParam(required = false) String type,
            @Parameter(description = "Фильтр по статусу") @RequestParam(required = false) String status
    );

    @Operation(summary = "Получить пространство по ID", security = @SecurityRequirement(name = CoworkingApiContractConfig.SECURITY_SCHEME_BEARER))
    @ApiResponse(responseCode = "200", description = "Пространство найдено")
    @ApiResponse(responseCode = "404", description = "Не найдено", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{id}")
    EntityModel<WorkspaceResponse> getWorkspaceById(@Parameter(description = "ID пространства", example = "1") @PathVariable Long id);

    @Operation(summary = "Создать пространство", security = @SecurityRequirement(name = CoworkingApiContractConfig.SECURITY_SCHEME_BEARER))
    @ApiResponse(responseCode = "201", description = "Пространство создано")
    @ApiResponse(responseCode = "400", description = "Ошибка валидации", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    ResponseEntity<EntityModel<WorkspaceResponse>> createWorkspace(@Valid @RequestBody CreateWorkspaceRequest request);

    @Operation(summary = "Полное обновление (PUT)", security = @SecurityRequirement(name = CoworkingApiContractConfig.SECURITY_SCHEME_BEARER))
    @ApiResponse(responseCode = "200", description = "Обновлено")
    @ApiResponse(responseCode = "404", description = "Не найдено", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    EntityModel<WorkspaceResponse> updateWorkspace(
            @Parameter(description = "ID пространства", example = "1") @PathVariable Long id,
            @Valid @RequestBody UpdateWorkspaceRequest request
    );

    @Operation(summary = "Частичное обновление (PATCH)", security = @SecurityRequirement(name = CoworkingApiContractConfig.SECURITY_SCHEME_BEARER))
    @ApiResponse(responseCode = "200", description = "Обновлено")
    @ApiResponse(responseCode = "404", description = "Не найдено", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PatchMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    EntityModel<WorkspaceResponse> patchWorkspace(
            @Parameter(description = "ID пространства", example = "1") @PathVariable Long id,
            @Valid @RequestBody PatchWorkspaceRequest request
    );

    @Operation(summary = "Удалить пространство", security = @SecurityRequirement(name = CoworkingApiContractConfig.SECURITY_SCHEME_BEARER))
    @ApiResponse(responseCode = "204", description = "Удалено (брони отменяются каскадно)")
    @ApiResponse(responseCode = "404", description = "Не найдено", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteWorkspace(@Parameter(description = "ID пространства", example = "1") @PathVariable Long id);

    @Operation(summary = "Брони пространства (суб-ресурс)", security = @SecurityRequirement(name = CoworkingApiContractConfig.SECURITY_SCHEME_BEARER))
    @ApiResponse(responseCode = "200", description = "Список броней пространства")
    @ApiResponse(responseCode = "404", description = "Не найдено", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{id}/bookings")
    PagedModel<EntityModel<BookingResponse>> getBookingsByWorkspace(
            @Parameter(description = "ID пространства", example = "1") @PathVariable Long id,
            @Parameter(description = "Номер страницы", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "20") @RequestParam(defaultValue = "20") int size
    );
}
