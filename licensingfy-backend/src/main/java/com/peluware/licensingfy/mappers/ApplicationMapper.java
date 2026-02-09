package com.peluware.licensingfy.mappers;

import com.peluware.licensingfy.dto.request.ApplicationRequest;
import com.peluware.licensingfy.dto.response.ApplicationResponse;
import com.peluware.licensingfy.schemas.entities.Application;
import com.peluware.licensingfy.utils.ReactiveMapper;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;


@ApplicationScoped
public class ApplicationMapper implements ReactiveMapper<Application, ApplicationRequest, ApplicationResponse> {

    @Override
    public Uni<Void> mapInput(ApplicationRequest input, Application entity, boolean isNew) {
        return Uni.createFrom().item(() -> {
            entity.setName(input.getName());
            entity.setUrl(input.getUrl());
            entity.setDescription(input.getDescription());
            return null;
        });
    }

    @Override
    public Uni<ApplicationResponse> mapOutput(Application entity) {
        return Uni.createFrom().item(() -> {
            var response = new ApplicationResponse();
            response.setId(entity.getId());
            response.setName(entity.getName());
            response.setUrl(entity.getUrl());
            response.setDescription(entity.getDescription());
            return response;
        });
    }
}
