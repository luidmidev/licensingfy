package com.peluware.licensingfy.dto.request;

import lombok.Data;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.jboss.resteasy.reactive.RestQuery;

@Data
public class CountQueryParams {

    @RestQuery("search")
    private String search;

    @RestQuery("query")
    @Schema(implementation = String.class)
    private String query;
}
