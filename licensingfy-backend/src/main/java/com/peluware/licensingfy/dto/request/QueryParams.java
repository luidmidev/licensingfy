package com.peluware.licensingfy.dto.request;

import com.peluware.domain.Order;
import com.peluware.omnisearch.OmniSearchOptions;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;
import org.jboss.resteasy.reactive.RestQuery;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class QueryParams extends CountQueryParams {

    @RestQuery("number")
    @NotNull
    @PositiveOrZero
    private Integer number = 0;

    @RestQuery("size")
    @NotNull
    @Positive
    @Max(100)
    private Integer size = 20;

    @RestQuery("sort")
    private List<Order> sort;

    public OmniSearchOptions toOmniSearchOptions() {
        return new OmniSearchOptions()
                .search(getSearch())
                .query(getQuery())
                .pagination(number, size)
                .sort(sort);
    }
}
