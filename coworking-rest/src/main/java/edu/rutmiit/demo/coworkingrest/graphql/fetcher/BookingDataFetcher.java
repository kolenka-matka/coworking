package edu.rutmiit.demo.coworkingrest.graphql.fetcher;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsMutation;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;
import edu.rutmiit.demo.coworkingapicontract.dto.BookingResponse;
import edu.rutmiit.demo.coworkingapicontract.dto.CreateBookingRequest;
import edu.rutmiit.demo.coworkingapicontract.dto.PagedResponse;
import edu.rutmiit.demo.coworkingrest.graphql.types.BookingConnectionGql;
import edu.rutmiit.demo.coworkingrest.graphql.types.BookingFilterGql;
import edu.rutmiit.demo.coworkingrest.graphql.types.CreateBookingInputGql;
import edu.rutmiit.demo.coworkingrest.graphql.types.PageInfoGql;
import edu.rutmiit.demo.coworkingrest.service.BookingService;
import edu.rutmiit.demo.coworkingrest.types.BookingListFilter;

import java.time.Instant;

@DgsComponent
public class BookingDataFetcher {

    private final BookingService bookingService;

    public BookingDataFetcher(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @DgsQuery
    public BookingResponse booking(@InputArgument String id) {
        return bookingService.findById(Long.parseLong(id));
    }

    @DgsQuery
    public BookingConnectionGql bookings(
            @InputArgument BookingFilterGql filter,
            @InputArgument Integer page,
            @InputArgument Integer size) {

        int pageNum = page != null ? page : 0;
        int pageSize = size != null ? size : 20;

        BookingListFilter listFilter = toListFilter(filter);
        PagedResponse<BookingResponse> paged = bookingService.findAll(pageNum, pageSize, listFilter);

        return new BookingConnectionGql(
                paged.content(),
                new PageInfoGql(paged.pageNumber(), paged.pageSize(), paged.totalPages(), paged.last()),
                (int) paged.totalElements());
    }

    @DgsMutation
    public BookingResponse createBooking(@InputArgument CreateBookingInputGql input) {
        Instant start = input.startTime() != null ? input.startTime().toInstant() : null;
        Instant end = input.endTime() != null ? input.endTime().toInstant() : null;
        CreateBookingRequest request = new CreateBookingRequest(
                Long.parseLong(input.workspaceId()), input.userName(), start, end);
        return bookingService.create(request);
    }

    @DgsMutation
    public boolean cancelBooking(@InputArgument String id) {
        bookingService.cancel(Long.parseLong(id));
        return true;
    }

    private static BookingListFilter toListFilter(BookingFilterGql filter) {
        if (filter == null) {
            return new BookingListFilter(null, null, null, null);
        }
        Long workspaceId = null;
        if (filter.workspaceId() != null && !filter.workspaceId().isBlank()) {
            workspaceId = Long.parseLong(filter.workspaceId());
        }
        Instant from = filter.from() != null ? filter.from().toInstant() : null;
        Instant to = filter.to() != null ? filter.to().toInstant() : null;
        return new BookingListFilter(workspaceId, filter.workspaceType(), from, to);
    }
}
