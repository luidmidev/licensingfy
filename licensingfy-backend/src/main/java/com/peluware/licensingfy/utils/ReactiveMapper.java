package com.peluware.licensingfy.utils;

import io.smallrye.mutiny.Uni;

public interface ReactiveMapper<ENTITY, INPUT, OUTPUT> {

    Uni<Void> mapInput(INPUT input, ENTITY entity, boolean isNew);

    Uni<OUTPUT> mapOutput(ENTITY entity);
}