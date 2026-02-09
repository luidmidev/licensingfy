package com.peluware.licensingfy.dto.request;

import com.peluware.domain.Order;
import com.peluware.domain.Pagination;
import com.peluware.domain.Sort;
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
    private List<Order> orders;

    public Pagination getPagination() {
        return Pagination.of(number, size);
    }

    public Sort getSort() {
        return Sort.by(orders);
    }
}
