package edu.rutmiit.demo.coworkingrest.controllers;

import org.springframework.hateoas.RepresentationModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api")
public class RootController {

    @GetMapping
    public RepresentationModel<?> getRoot() {
        RepresentationModel<?> rootModel = new RepresentationModel<>();
        rootModel.add(
                linkTo(methodOn(WorkspaceController.class).getAllWorkspaces(0, 20, null, null)).withRel("workspaces"),
                linkTo(methodOn(BookingController.class).getAllBookings(null, null, null, null, 0, 20)).withRel("bookings")
        );
        return rootModel;
    }
}
