package com.peluware.licensingfy.dto.request;

import com.peluware.omnisearch.OmniSearchBaseOptions;
import cz.jirutka.rsql.parser.ast.Node;
import lombok.Data;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.jboss.resteasy.reactive.RestQuery;

@Data
public class CountQueryParams {

    @RestQuery("search")
    private String search;

    @RestQuery("query")
    @Schema(implementation = String.class)
    private Node query;

    public OmniSearchBaseOptions toOmniSearchOptions() {
        return new OmniSearchBaseOptions()
                .search(search)
                .query(query);
    }
}
