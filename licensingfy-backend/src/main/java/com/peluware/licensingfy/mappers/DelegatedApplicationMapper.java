package com.peluware.licensingfy.mappers;

import com.peluware.licensingfy.dto.request.DelegatedApplicationRequest;
import com.peluware.licensingfy.dto.response.DelegatedApplicationResponse;
import com.peluware.licensingfy.schemas.entities.Application;
import com.peluware.licensingfy.schemas.entities.DelegatedApplication;
import com.peluware.licensingfy.utils.ReactiveMapper;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.NotFoundException;
import org.everit.json.schema.loader.SchemaLoader;
import org.hibernate.reactive.mutiny.Mutiny;
import org.json.JSONObject;

@ApplicationScoped
public class DelegatedApplicationMapper implements ReactiveMapper<DelegatedApplication, DelegatedApplicationRequest, DelegatedApplicationResponse> {

    private final ApplicationMapper applicationMapper;
    private final Mutiny.SessionFactory sessionFactory;

    public DelegatedApplicationMapper(ApplicationMapper applicationMapper, Mutiny.SessionFactory sessionFactory) {
        this.applicationMapper = applicationMapper;
        this.sessionFactory = sessionFactory;
    }

    @Override
    public Uni<Void> mapInput(DelegatedApplicationRequest request, DelegatedApplication entity, boolean isNew) {
        return Uni.createFrom().item(() -> {
                    entity.setName(request.getName());
                    entity.setUserId(request.getUserId());
                    entity.setDescription(request.getDescription());
                    entity.setActive(request.isActive());
                    entity.setMaxLicences(request.getMaxLicences());
                    entity.setVerificationSchema(request.getVerifiers());
                    return null;
                })
                .onItem().call(() -> setApplicationInEntity(entity, request))
                .replaceWithVoid();
    }

    @Override
    public Uni<DelegatedApplicationResponse> mapOutput(DelegatedApplication entity) {
        return Uni.createFrom().item(() -> {
                    var response = new DelegatedApplicationResponse();
                    response.setId(entity.getId());
                    response.setName(entity.getName());
                    response.setUserId(entity.getUserId());
                    response.setDescription(entity.getDescription());
                    response.setActive(entity.isActive());
                    response.setMaxLicences(entity.getMaxLicences());
                    var verificationSchema = entity.getVerificationSchema();
                    if (verificationSchema != null) {
                        // Validate schema
                        SchemaLoader.load(new JSONObject(verificationSchema));
                    }
                    response.setVerificationSchema(verificationSchema);
                    return response;
                })
                .onItem().call(response -> setApplicationInResponse(response, entity));
    }

    private Uni<Void> setApplicationInEntity(DelegatedApplication entity, DelegatedApplicationRequest request) {
        var applicationId = request.getApplicationId();
        return sessionFactory.withSession(session ->
                session.find(Application.class, applicationId)
                        .onItem().ifNull().failWith(() -> new NotFoundException("No se encontró la aplicación"))
                        .invoke(entity::setApplication)
                        .replaceWithVoid()
        );
    }

    private Uni<?> setApplicationInResponse(DelegatedApplicationResponse response, DelegatedApplication entity) {
        var application = entity.getApplication();
        return applicationMapper.mapOutput(application)
                .onItem().invoke(response::setApplication);
    }

}
