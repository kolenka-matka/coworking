package edu.rutmiit.demo.coworkingrest.graphql.types;

import edu.rutmiit.demo.coworkingapicontract.dto.WorkspaceResponse;
import java.util.List;

public record WorkspaceConnectionGql(
        List<WorkspaceResponse> content,
        PageInfoGql pageInfo,
        int totalElements
) {}
