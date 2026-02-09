package com.peluware.licensingfy.dto.response;


import java.util.List;
import java.util.Objects;

import com.peluware.domain.Page;
import org.jspecify.annotations.Nullable;
import com.fasterxml.jackson.annotation.JsonProperty;

public record PageResponse<T>(Page<T> page) {

    @JsonProperty("content")
    public List<T> getContent() {
        return page.getContent();
    }

    @JsonProperty("page")
    public PageDetails getDetails() {
        var pagination = page.getPagination();
        var size = pagination.isPaginated() ? pagination.getSize() : page.getContent().size();
        var number = pagination.isPaginated() ? pagination.getNumber() : 0;
        return new PageDetails(size, number, page.getTotalElements(), page.getTotalPages());
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof PageResponse<?>(Page<?> page1))) {
            return false;
        }
        return Objects.equals(this.page, page1);
    }

    public record PageDetails(long size, long number, long totalElements, long totalPages) {
    }
}
