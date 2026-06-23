package edu.rutmiit.demo.coworkingrest.assemblers;

import edu.rutmiit.demo.coworkingapicontract.dto.WorkspaceResponse;
import edu.rutmiit.demo.coworkingrest.controllers.WorkspaceController;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class WorkspaceModelAssembler implements RepresentationModelAssembler<WorkspaceResponse, EntityModel<WorkspaceResponse>> {

    @Override
    public EntityModel<WorkspaceResponse> toModel(WorkspaceResponse workspace) {
        return EntityModel.of(workspace,
                linkTo(methodOn(WorkspaceController.class).getWorkspaceById(workspace.getId())).withSelfRel(),
                linkTo(methodOn(WorkspaceController.class).getBookingsByWorkspace(workspace.getId(), 0, 20)).withRel("bookings"),
                linkTo(methodOn(WorkspaceController.class).getAllWorkspaces(0, 20, null, null)).withRel("collection")
        );
    }
}
