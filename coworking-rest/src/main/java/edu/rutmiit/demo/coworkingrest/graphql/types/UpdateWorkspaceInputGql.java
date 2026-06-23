package edu.rutmiit.demo.coworkingrest.graphql.types;

import edu.rutmiit.demo.coworkingapicontract.dto.enums.WorkspaceStatus;
import edu.rutmiit.demo.coworkingapicontract.dto.enums.WorkspaceType;

public record UpdateWorkspaceInputGql(
        String name,
        WorkspaceType type,
        String location,
        Integer capacity,
        Double pricePerHour,
        WorkspaceStatus status
) {}
