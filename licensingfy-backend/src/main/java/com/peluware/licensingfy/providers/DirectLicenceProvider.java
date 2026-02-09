package com.peluware.licensingfy.providers;


import com.peluware.domain.Page;
import com.peluware.domain.Pagination;
import com.peluware.domain.Sort;
import com.peluware.freddy.cruder.hibernate.reactive.HibernateCrudProvider;
import com.peluware.freddy.cruder.reactive.mutiny.MutinyCrudEvents;
import com.peluware.licensingfy.dto.request.DirectLicenceRequest;
import com.peluware.licensingfy.dto.response.LicenceResponse;
import com.peluware.licensingfy.mappers.LicenceMapper;
import com.peluware.licensingfy.schemas.entities.*;
import com.peluware.licensingfy.utils.UniUtils;
import com.peluware.omnisearch.hibernate.reactive.HibernateOmniSearch;
import io.smallrye.mutiny.Uni;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.ws.rs.BadRequestException;
import org.hibernate.reactive.mutiny.Mutiny;

import java.util.function.Supplier;

@Singleton
@RolesAllowed("admin")
public class DirectLicenceProvider extends HibernateCrudProvider<DirectLicence, Long, DirectLicenceRequest, LicenceResponse> {

    private final LicenceMapper mapper;

    @Inject
    protected DirectLicenceProvider(Mutiny.SessionFactory sessionFactory, HibernateOmniSearch omniSearch, LicenceMapper mapper) {
        super(sessionFactory, omniSearch, DirectLicence.class);
        this.mapper = mapper;
    }


    @Override
    protected Uni<Void> mapInput(DirectLicenceRequest request, DirectLicence entity, boolean isNew) {
        return mapper.mapInput(request, entity, isNew)
                .call(() -> setApplication(entity, request));
    }

    @Override
    protected Uni<LicenceResponse> mapOutput(DirectLicence entity) {
        return mapper.mapOutput(entity);
    }

    @Override
    protected Uni<Page<DirectLicence>> internalPage(String search, String query, Pagination pagination, Sort sort) {
        return super.internalPage(search, query, pagination, sort)
                .onItem().call(page -> {
                    var unis = page.<Supplier<Uni<Void>>>map(entity -> entity::fetchRelationships);
                    return UniUtils.chained(unis.getContent());
                });
    }

    @Override
    protected Uni<DirectLicence> internalFind(Long id) {
        return super.internalFind(id)
                .onItem().call(DirectLicence::fetchRelationships);
    }

    @Override
    protected Uni<DirectLicence> internalUpdate(DirectLicence entity) {
        return super.internalUpdate(entity)
                .onItem().call(DirectLicence::fetchRelationships);
    }

    protected Uni<Void> setApplication(DirectLicence entity, DirectLicenceRequest request) {
        var applicationId = request.getApplicationId();
        return sessionFactory.withSession(session ->
                session.find(Application.class, applicationId)
                        .onItem().ifNull().failWith(() -> new BadRequestException("No se encontró la aplicacion"))
                        .invoke(entity::setApplication)
                        .replaceWithVoid()
        );
    }

    @Override
    protected MutinyCrudEvents<DirectLicence, Long, DirectLicenceRequest> registerEvents() {
        return new MutinyCrudEvents<>() {
        };
    }
}
