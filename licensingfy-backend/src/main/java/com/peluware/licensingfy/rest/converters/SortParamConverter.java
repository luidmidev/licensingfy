package com.peluware.licensingfy.rest.converters;

import com.peluware.domain.Order;
import jakarta.ws.rs.ext.ParamConverter;

public class SortParamConverter implements ParamConverter<Order> {

    @Override
    public Order fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        var parts = value.split(",");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid sort parameter format. Expected format: field,direction");
        }
        var field = parts[0].trim();
        var direction = parts[1].trim().toUpperCase();

        var isAscending = direction.equalsIgnoreCase("asc");
        if (!isAscending && !direction.equalsIgnoreCase("desc")) {
            throw new IllegalArgumentException("Invalid sort direction. Expected 'ASC' or 'DESC'");
        }
        return new Order(field, isAscending
                ? Order.Direction.ASC
                : Order.Direction.DESC
        );
    }

    @Override
    public String toString(Order value) {
        return value.property() + "," + value.direction().name();
    }
}
