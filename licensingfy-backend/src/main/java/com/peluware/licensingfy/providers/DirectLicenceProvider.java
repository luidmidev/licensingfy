package com.peluware.licensingfy.providers;


import com.peluware.domain.Page;
import com.peluware.licensingfy.dto.request.DirectLicenceRequest;
import com.peluware.licensingfy.dto.request.QueryParams;
import com.peluware.licensingfy.dto.response.LicenceResponse;
import com.peluware.licensingfy.mappers.LicenceMapper;
import com.peluware.licensingfy.models.entities.*;
import com.peluware.licensingfy.utils.PageUtils;
import com.peluware.licensingfy.utils.UniUtils;
import com.peluware.omnisearch.hibernate.reactive.HibernateOmniSearch;
import io.smallrye.mutiny.Uni;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import org.hibernate.reactive.mutiny.Mutiny;

import java.time.Instant;
import java.util.function.Supplier;

@ApplicationScoped
@RolesAllowed("admin")
public class DirectLicenceProvider {

    private final Mutiny.SessionFactory sf;
    private final HibernateOmniSearch os;
    private final LicenceMapper mapper;

    protected DirectLicenceProvider(Mutiny.SessionFactory sf, HibernateOmniSearch os, LicenceMapper mapper) {
        this.sf = sf;
        this.os = os;
        this.mapper = mapper;
    }

    public Uni<Page<LicenceResponse>> page(@NotNull @Valid QueryParams params) {
        return sf.withSession(_ ->
                os.page(DirectLicence.class, params.toOmniSearchOptions())
                        .call(page -> {
                            var unis = PageUtils.mapContent(page, (licence) -> (Supplier<Uni<Void>>) licence::fetchRelationships);
                            return UniUtils.chained(unis);
                        })
                        .map(page -> PageUtils.map(page, mapper::toResponse))
        );
    }

    public Uni<LicenceResponse> find(@NotNull Long id) {
        return sf.withSession(_ ->
                findEntity(id)
                        .call(DirectLicence::fetchRelationships)
                        .map(mapper::toResponse)
        );
    }

    public Uni<LicenceResponse> create(@NotNull @Valid DirectLicenceRequest request) {
        return sf.withTransaction((session, _) ->
                Uni.createFrom().item(new DirectLicence())
                        .invoke(licence -> mapper.toEntity(request, licence))
                        .call(licence -> setApplication(request, licence))
                        .invoke(licence -> licence.setGenerationDate(Instant.now()))
                        .call(session::persist)
                        .map(mapper::toResponse)
        );
    }

    public Uni<LicenceResponse> update(@NotNull Long id, @NotNull @Valid DirectLicenceRequest request) {
        return sf.withTransaction((session, _) ->
                findEntity(id)
                        .invoke(licence -> mapper.toEntity(request, licence))
                        .flatMap(session::merge)
                        .call(DirectLicence::fetchRelationships)
                        .map(mapper::toResponse)
        );
    }

    public Uni<Void> delete(@NotNull Long id) {
        return sf.withTransaction((session, _) ->
                findEntity(id)
                        .flatMap(session::remove)
                        .replaceWithVoid()
        );
    }

    protected Uni<Void> setApplication(DirectLicenceRequest dto, DirectLicence entity) {
        return sf.withSession(session ->
                session.find(Application.class, dto.getApplicationId())
                        .onItem().ifNull().failWith(() -> new BadRequestException("No se encontró la aplicacion"))
                        .invoke(entity::setApplication)
                        .replaceWithVoid()
        );
    }

    private Uni<DirectLicence> findEntity(Long id) {
        return sf.withSession(session -> session.find(DirectLicence.class, id))
                .onItem().ifNull().failWith(() -> new NotFoundException("No se encontró la licencia"));
    }

}
