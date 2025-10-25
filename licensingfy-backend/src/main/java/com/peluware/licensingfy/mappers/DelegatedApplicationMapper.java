package com.peluware.licensingfy.mappers;

import com.peluware.licensingfy.dto.request.DelegatedApplicationRequest;
import com.peluware.licensingfy.dto.response.DelegatedApplicationResponse;
import com.peluware.licensingfy.models.entities.DelegatedApplication;
import com.peluware.licensingfy.utils.EntityMapper;
import jakarta.enterprise.context.ApplicationScoped;
import org.json.JSONObject;

@ApplicationScoped
public class DelegatedApplicationMapper implements EntityMapper<DelegatedApplicationRequest, DelegatedApplicationResponse, DelegatedApplication> {

    private final ApplicationMapper applicationMapper;

    public DelegatedApplicationMapper(ApplicationMapper applicationMapper) {
        this.applicationMapper = applicationMapper;
    }

    @Override
    public void toEntity(DelegatedApplicationRequest request, DelegatedApplication entity) {
        entity.setName(request.getName());
        entity.setUserId(request.getUserId());
        entity.setDescription(request.getDescription());
        entity.setActive(request.isActive());
        entity.setMaxLicences(request.getMaxLicences());
        var customVerifiersSchema = request.getCustomVerifiersSchema();
        if (customVerifiersSchema != null) {
            entity.setCustomVerifiersSchema(new JSONObject(customVerifiersSchema));
        } else {
            entity.setCustomVerifiersSchema(null);
        }
    }

    @Override
    public DelegatedApplicationResponse toResponse(DelegatedApplication entity) {
        var response = new DelegatedApplicationResponse();
        response.setId(entity.getId());
        response.setName(entity.getName());
        response.setUserId(entity.getUserId());
        response.setDescription(entity.getDescription());
        response.setActive(entity.isActive());
        response.setMaxLicences(entity.getMaxLicences());
        var customVerifiersSchema = entity.getCustomVerifiersSchema();
        if (customVerifiersSchema != null) {
            response.setCustomVerifiersSchema(customVerifiersSchema.toMap());
        } else {
            response.setCustomVerifiersSchema(null);
        }
        var application = entity.getApplication();
        response.setApplication(applicationMapper.toResponse(application));
        return response;
    }
}
