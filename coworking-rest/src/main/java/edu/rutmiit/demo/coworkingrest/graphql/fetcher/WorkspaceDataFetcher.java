package edu.rutmiit.demo.coworkingrest.graphql.fetcher;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsMutation;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;
import edu.rutmiit.demo.coworkingapicontract.dto.*;
import edu.rutmiit.demo.coworkingrest.graphql.types.*;
import edu.rutmiit.demo.coworkingrest.service.WorkspaceService;
import edu.rutmiit.demo.coworkingrest.types.WorkspaceListFilter;

@DgsComponent
public class WorkspaceDataFetcher {

    private final WorkspaceService workspaceService;

    public WorkspaceDataFetcher(WorkspaceService workspaceService) {
        this.workspaceService = workspaceService;
    }

    @DgsQuery
    public WorkspaceResponse workspace(@InputArgument String id) {
        return workspaceService.findById(Long.parseLong(id));
    }

    @DgsQuery
    public WorkspaceConnectionGql workspaces(
            @InputArgument WorkspaceFilterGql filter,
            @InputArgument Integer page,
            @InputArgument Integer size) {

        int pageNum = page != null ? page : 0;
        int pageSize = size != null ? size : 20;

        WorkspaceListFilter listFilter = filter != null
                ? new WorkspaceListFilter(filter.type(), filter.status())
                : new WorkspaceListFilter(null, null);

        PagedResponse<WorkspaceResponse> paged = workspaceService.findAll(pageNum, pageSize, listFilter);

        return new WorkspaceConnectionGql(
                paged.content(),
                new PageInfoGql(paged.pageNumber(), paged.pageSize(), paged.totalPages(), paged.last()),
                (int) paged.totalElements());
    }

    @DgsMutation
    public WorkspaceResponse createWorkspace(@InputArgument CreateWorkspaceInputGql input) {
        CreateWorkspaceRequest request = new CreateWorkspaceRequest(
                input.name(), input.type(), input.location(), input.capacity(), input.pricePerHour());
        return workspaceService.create(request);
    }

    @DgsMutation
    public WorkspaceResponse updateWorkspace(@InputArgument String id, @InputArgument UpdateWorkspaceInputGql input) {
        UpdateWorkspaceRequest request = new UpdateWorkspaceRequest(
                input.name(), input.type(), input.location(), input.capacity(), input.pricePerHour(), input.status());
        return workspaceService.update(Long.parseLong(id), request);
    }

    @DgsMutation
    public WorkspaceResponse patchWorkspace(@InputArgument String id, @InputArgument PatchWorkspaceInputGql input) {
        PatchWorkspaceRequest request = new PatchWorkspaceRequest(
                input.name(), input.type(), input.location(), input.capacity(), input.pricePerHour(), input.status());
        return workspaceService.patch(Long.parseLong(id), request);
    }

    @DgsMutation
    public boolean deleteWorkspace(@InputArgument String id) {
        workspaceService.delete(Long.parseLong(id));
        return true;
    }
}
