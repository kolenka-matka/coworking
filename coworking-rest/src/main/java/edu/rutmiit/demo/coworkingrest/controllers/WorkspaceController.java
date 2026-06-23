package edu.rutmiit.demo.coworkingrest.controllers;

import edu.rutmiit.demo.coworkingapicontract.dto.*;
import edu.rutmiit.demo.coworkingapicontract.endpoints.WorkspaceApi;
import edu.rutmiit.demo.coworkingrest.assemblers.BookingModelAssembler;
import edu.rutmiit.demo.coworkingrest.assemblers.WorkspaceModelAssembler;
import edu.rutmiit.demo.coworkingrest.service.BookingService;
import edu.rutmiit.demo.coworkingrest.service.WorkspaceService;
import edu.rutmiit.demo.coworkingrest.types.WorkspaceListFilter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WorkspaceController implements WorkspaceApi {

    private final WorkspaceService workspaceService;
    private final BookingService bookingService;
    private final WorkspaceModelAssembler workspaceModelAssembler;
    private final BookingModelAssembler bookingModelAssembler;
    private final PagedResourcesAssembler<WorkspaceResponse> pagedWorkspacesAssembler;
    private final PagedResourcesAssembler<BookingResponse> pagedBookingsAssembler;

    public WorkspaceController(WorkspaceService workspaceService,
                              BookingService bookingService,
                              WorkspaceModelAssembler workspaceModelAssembler,
                              BookingModelAssembler bookingModelAssembler,
                              PagedResourcesAssembler<WorkspaceResponse> pagedWorkspacesAssembler,
                              PagedResourcesAssembler<BookingResponse> pagedBookingsAssembler) {
        this.workspaceService = workspaceService;
        this.bookingService = bookingService;
        this.workspaceModelAssembler = workspaceModelAssembler;
        this.bookingModelAssembler = bookingModelAssembler;
        this.pagedWorkspacesAssembler = pagedWorkspacesAssembler;
        this.pagedBookingsAssembler = pagedBookingsAssembler;
    }

    @Override
    public PagedModel<EntityModel<WorkspaceResponse>> getAllWorkspaces(int page, int size, String type, String status) {
        PagedResponse<WorkspaceResponse> paged = workspaceService.findAll(page, size, new WorkspaceListFilter(type, status));
        Page<WorkspaceResponse> springPage = new PageImpl<>(
                paged.content(), PageRequest.of(paged.pageNumber(), paged.pageSize()), paged.totalElements());
        return pagedWorkspacesAssembler.toModel(springPage, workspaceModelAssembler);
    }

    @Override
    public EntityModel<WorkspaceResponse> getWorkspaceById(Long id) {
        return workspaceModelAssembler.toModel(workspaceService.findById(id));
    }

    @Override
    public ResponseEntity<EntityModel<WorkspaceResponse>> createWorkspace(CreateWorkspaceRequest request) {
        WorkspaceResponse created = workspaceService.create(request);
        EntityModel<WorkspaceResponse> model = workspaceModelAssembler.toModel(created);
        return ResponseEntity.created(model.getRequiredLink("self").toUri()).body(model);
    }

    @Override
    public EntityModel<WorkspaceResponse> updateWorkspace(Long id, UpdateWorkspaceRequest request) {
        return workspaceModelAssembler.toModel(workspaceService.update(id, request));
    }

    @Override
    public EntityModel<WorkspaceResponse> patchWorkspace(Long id, PatchWorkspaceRequest request) {
        return workspaceModelAssembler.toModel(workspaceService.patch(id, request));
    }

    @Override
    public void deleteWorkspace(Long id) {
        workspaceService.delete(id);
    }

    @Override
    public PagedModel<EntityModel<BookingResponse>> getBookingsByWorkspace(Long id, int page, int size) {
        PagedResponse<BookingResponse> paged = bookingService.findAllForWorkspace(id, page, size);
        Page<BookingResponse> springPage = new PageImpl<>(
                paged.content(), PageRequest.of(paged.pageNumber(), paged.pageSize()), paged.totalElements());
        return pagedBookingsAssembler.toModel(springPage, bookingModelAssembler);
    }
}
