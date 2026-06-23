package edu.rutmiit.demo.coworkingrest.assemblers;

import edu.rutmiit.demo.coworkingapicontract.dto.BookingResponse;
import edu.rutmiit.demo.coworkingrest.controllers.BookingController;
import edu.rutmiit.demo.coworkingrest.controllers.WorkspaceController;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class BookingModelAssembler implements RepresentationModelAssembler<BookingResponse, EntityModel<BookingResponse>> {

    @Override
    public EntityModel<BookingResponse> toModel(BookingResponse booking) {
        EntityModel<BookingResponse> model = EntityModel.of(booking,
                linkTo(methodOn(BookingController.class).getBookingById(booking.getId())).withSelfRel(),
                linkTo(methodOn(BookingController.class).getAllBookings(null, null, null, null, 0, 20)).withRel("collection")
        );
        if (booking.getWorkspaceId() != null) {
            model.add(linkTo(methodOn(WorkspaceController.class).getWorkspaceById(booking.getWorkspaceId())).withRel("workspace"));
        }
        return model;
    }
}
