package com.peluware.licensingfy.utils;

public interface EntityMapper<REQ, RES, E> {

    void toEntity(REQ request, E entity);

    RES toResponse(E entity);
}