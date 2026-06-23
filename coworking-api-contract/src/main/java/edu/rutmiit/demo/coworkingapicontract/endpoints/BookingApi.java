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
import java.time.Instant;

@Tag(name = "Bookings", description = "Работа с бронированиями пространств")
@RequestMapping(value = "/api/bookings", produces = MediaType.APPLICATION_JSON_VALUE)
public interface BookingApi {

    @Operation(summary = "Получить бронь по ID", security = @SecurityRequirement(name = CoworkingApiContractConfig.SECURITY_SCHEME_BEARER))
    @ApiResponse(responseCode = "200", description = "Бронь найдена")
    @ApiResponse(responseCode = "404", description = "Не найдено", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{id}")
    EntityModel<BookingResponse> getBookingById(@Parameter(description = "ID брони", example = "1001") @PathVariable Long id);

    @Operation(summary = "Список броней с фильтрацией", security = @SecurityRequirement(name = CoworkingApiContractConfig.SECURITY_SCHEME_BEARER))
    @ApiResponse(responseCode = "200", description = "Постраничный список")
    @GetMapping
    PagedModel<EntityModel<BookingResponse>> getAllBookings(
            @Parameter(description = "Фильтр по ID пространства") @RequestParam(required = false) Long workspaceId,
            @Parameter(description = "Фильтр по типу пространства") @RequestParam(required = false) String workspaceType,
            @Parameter(description = "Начало диапазона (UTC)") @RequestParam(required = false) Instant from,
            @Parameter(description = "Конец диапазона (UTC)") @RequestParam(required = false) Instant to,
            @Parameter(description = "Номер страницы", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "20") @RequestParam(defaultValue = "20") int size
    );

    @Operation(summary = "Создать бронь", security = @SecurityRequirement(name = CoworkingApiContractConfig.SECURITY_SCHEME_BEARER))
    @ApiResponse(responseCode = "201", description = "Бронь создана")
    @ApiResponse(responseCode = "400", description = "Ошибка валидации", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Пространство не найдено", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    ResponseEntity<EntityModel<BookingResponse>> createBooking(@Valid @RequestBody CreateBookingRequest request);

    @Operation(summary = "Отменить бронь", security = @SecurityRequirement(name = CoworkingApiContractConfig.SECURITY_SCHEME_BEARER))
    @ApiResponse(responseCode = "204", description = "Бронь отменена")
    @ApiResponse(responseCode = "404", description = "Не найдено", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void cancelBooking(@Parameter(description = "ID брони", example = "1001") @PathVariable Long id);
}
