package edu.rutmiit.demo.coworkingrest.graphql.fetcher;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsData;
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment;
import com.netflix.graphql.dgs.InputArgument;
import edu.rutmiit.demo.coworkingapicontract.dto.BookingResponse;
import edu.rutmiit.demo.coworkingapicontract.dto.PagedResponse;
import edu.rutmiit.demo.coworkingapicontract.dto.WorkspaceResponse;
import edu.rutmiit.demo.coworkingrest.graphql.types.BookingConnectionGql;
import edu.rutmiit.demo.coworkingrest.graphql.types.PageInfoGql;
import edu.rutmiit.demo.coworkingrest.service.BookingService;
import edu.rutmiit.demo.coworkingrest.types.BookingListFilter;

@DgsComponent
public class WorkspaceBookingsDataFetcher {

    private final BookingService bookingService;

    public WorkspaceBookingsDataFetcher(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @DgsData(parentType = "Workspace", field = "bookings")
    public BookingConnectionGql bookings(
            DgsDataFetchingEnvironment dfe,
            @InputArgument Integer page,
            @InputArgument Integer size) {

        WorkspaceResponse workspace = dfe.getSource();
        int pageNum = page != null ? page : 0;
        int pageSize = size != null ? size : 20;

        PagedResponse<BookingResponse> paged = bookingService.findAll(
                pageNum, pageSize, new BookingListFilter(workspace.getId(), null, null, null));

        return new BookingConnectionGql(
                paged.content(),
                new PageInfoGql(paged.pageNumber(), paged.pageSize(), paged.totalPages(), paged.last()),
                (int) paged.totalElements());
    }
}
