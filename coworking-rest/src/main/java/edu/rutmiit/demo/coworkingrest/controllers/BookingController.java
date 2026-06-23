package edu.rutmiit.demo.coworkingrest.controllers;

import edu.rutmiit.demo.coworkingapicontract.dto.BookingResponse;
import edu.rutmiit.demo.coworkingapicontract.dto.CreateBookingRequest;
import edu.rutmiit.demo.coworkingapicontract.dto.PagedResponse;
import edu.rutmiit.demo.coworkingapicontract.endpoints.BookingApi;
import edu.rutmiit.demo.coworkingrest.assemblers.BookingModelAssembler;
import edu.rutmiit.demo.coworkingrest.service.BookingService;
import edu.rutmiit.demo.coworkingrest.types.BookingListFilter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
public class BookingController implements BookingApi {

    private final BookingService bookingService;
    private final BookingModelAssembler bookingModelAssembler;
    private final PagedResourcesAssembler<BookingResponse> pagedResourcesAssembler;

    public BookingController(BookingService bookingService,
                             BookingModelAssembler bookingModelAssembler,
                             PagedResourcesAssembler<BookingResponse> pagedResourcesAssembler) {
        this.bookingService = bookingService;
        this.bookingModelAssembler = bookingModelAssembler;
        this.pagedResourcesAssembler = pagedResourcesAssembler;
    }

    @Override
    public EntityModel<BookingResponse> getBookingById(Long id) {
        return bookingModelAssembler.toModel(bookingService.findById(id));
    }

    @Override
    public PagedModel<EntityModel<BookingResponse>> getAllBookings(Long workspaceId, String workspaceType,
                                                                   Instant from, Instant to,
                                                                   int page, int size) {
        PagedResponse<BookingResponse> paged = bookingService.findAll(
                page, size, new BookingListFilter(workspaceId, workspaceType, from, to));
        Page<BookingResponse> springPage = new PageImpl<>(
                paged.content(), PageRequest.of(paged.pageNumber(), paged.pageSize()), paged.totalElements());
        return pagedResourcesAssembler.toModel(springPage, bookingModelAssembler);
    }

    @Override
    public ResponseEntity<EntityModel<BookingResponse>> createBooking(CreateBookingRequest request) {
        BookingResponse created = bookingService.create(request);
        EntityModel<BookingResponse> model = bookingModelAssembler.toModel(created);
        return ResponseEntity.created(model.getRequiredLink("self").toUri()).body(model);
    }

    @Override
    public void cancelBooking(Long id) {
        bookingService.cancel(id);
    }
}
