package com.peluware.licensingfy.mappers;

import com.peluware.licensingfy.dto.request.ApplicationRequest;
import com.peluware.licensingfy.dto.response.ApplicationResponse;
import com.peluware.licensingfy.models.entities.Application;
import com.peluware.licensingfy.utils.EntityMapper;
import jakarta.enterprise.context.ApplicationScoped;


@ApplicationScoped
public class ApplicationMapper implements EntityMapper<ApplicationRequest, ApplicationResponse, Application> {

    public void toEntity(ApplicationRequest request, Application entity) {
        entity.setName(request.getName());
        entity.setUrl(request.getUrl());
        entity.setDescription(request.getDescription());
    }

    public ApplicationResponse toResponse(Application entity) {
        var response = new ApplicationResponse();
        response.setId(entity.getId());
        response.setName(entity.getName());
        response.setUrl(entity.getUrl());
        response.setDescription(entity.getDescription());
        return response;
    }
}
