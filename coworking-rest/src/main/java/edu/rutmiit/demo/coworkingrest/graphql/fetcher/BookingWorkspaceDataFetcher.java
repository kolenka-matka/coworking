package edu.rutmiit.demo.coworkingrest.graphql.fetcher;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsData;
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment;
import edu.rutmiit.demo.coworkingapicontract.dto.BookingResponse;
import edu.rutmiit.demo.coworkingapicontract.dto.WorkspaceResponse;
import edu.rutmiit.demo.coworkingrest.service.WorkspaceService;

@DgsComponent
public class BookingWorkspaceDataFetcher {

    private final WorkspaceService workspaceService;

    public BookingWorkspaceDataFetcher(WorkspaceService workspaceService) {
        this.workspaceService = workspaceService;
    }

    @DgsData(parentType = "Booking", field = "workspace")
    public WorkspaceResponse workspace(DgsDataFetchingEnvironment dfe) {
        BookingResponse booking = dfe.getSource();
        return workspaceService.findById(booking.getWorkspaceId());
    }
}
