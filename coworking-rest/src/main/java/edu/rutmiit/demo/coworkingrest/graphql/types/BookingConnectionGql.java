package edu.rutmiit.demo.coworkingrest.graphql.types;

import edu.rutmiit.demo.coworkingapicontract.dto.BookingResponse;
import java.util.List;

public record BookingConnectionGql(
        List<BookingResponse> content,
        PageInfoGql pageInfo,
        int totalElements
) {}
