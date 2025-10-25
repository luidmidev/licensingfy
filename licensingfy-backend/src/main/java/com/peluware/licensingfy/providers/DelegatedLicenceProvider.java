package com.peluware.licensingfy.providers;


import com.peluware.domain.Page;
import com.peluware.licensingfy.dto.request.DelegatedLicenceRequest;
import com.peluware.licensingfy.dto.request.QueryParams;
import com.peluware.licensingfy.dto.response.LicenceResponse;
import com.peluware.licensingfy.mappers.LicenceMapper;
import com.peluware.licensingfy.models.entities.*;
import com.peluware.licensingfy.utils.PageUtils;
import com.peluware.licensingfy.utils.UniUtils;
import com.peluware.omnisearch.hibernate.reactive.HibernateOmniSearch;
import io.quarkus.security.Authenticated;
import io.quarkus.security.identity.SecurityIdentity;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.unchecked.Unchecked;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import org.everit.json.schema.ValidationException;
import org.everit.json.schema.loader.SchemaLoader;
import org.hibernate.reactive.mutiny.Mutiny;
import org.json.JSONObject;

import java.util.function.Supplier;

import static com.peluware.licensingfy.utils.RSQL.and;
import static com.peluware.licensingfy.utils.RSQL.eq;

@ApplicationScoped
@Authenticated
public class DelegatedLicenceProvider {

    private final Mutiny.SessionFactory sf;
    private final HibernateOmniSearch os;
    private final SecurityIdentity identity;
    private final LicenceMapper mapper;

    public DelegatedLicenceProvider(Mutiny.SessionFactory sf, HibernateOmniSearch os, SecurityIdentity identity, LicenceMapper mapper) {
        this.sf = sf;
        this.os = os;
        this.identity = identity;
        this.mapper = mapper;
    }

    public Uni<Page<LicenceResponse>> page(@NotNull @Valid QueryParams params) {
        var searchOptions = params.toOmniSearchOptions();

        // Filtramos las delegaciones por el usuario actual
        if (!identity.hasRole("admin")) {
            var query = searchOptions.getQuery();
            var userId = identity.getPrincipal().getName();
            searchOptions.query(and(
                    query,
                    eq("delegatedApplication.userId", userId)
            ));
        }

        return os.page(DelegatedLicence.class, searchOptions)
                .call(page -> {
                    var unis = PageUtils.mapContent(page, (licence) -> (Supplier<Uni<Void>>) licence::fetchRelationships);
                    return UniUtils.chained(unis);
                })
                .map(page -> PageUtils.map(page, mapper::toResponse));
    }

    public Uni<LicenceResponse> find(@NotNull Long id) {
        return findEntity(id)
                .call(DelegatedLicence::fetchRelationships)
                .map(mapper::toResponse);
    }

    public Uni<LicenceResponse> create(@NotNull @Valid DelegatedLicenceRequest request) {
        return sf.withTransaction((session, _) ->
                Uni.createFrom().item(new DelegatedLicence())
                        .invoke(licence -> mapper.toEntity(request, licence))
                        .call(licence -> setDelegatedApplication(request, licence))
                        .call(session::persist)
                        .map(mapper::toResponse)
        );
    }

    public Uni<LicenceResponse> update(@NotNull Long id, @NotNull @Valid DelegatedLicenceRequest request) {
        return sf.withTransaction((session, _) ->
                findEntity(id)
                        .invoke(entity -> mapper.toEntity(request, entity))
                        .flatMap(session::merge)
                        .call(DelegatedLicence::fetchRelationships)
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

    private Uni<Void> setDelegatedApplication(DelegatedLicenceRequest dto, DelegatedLicence entity) {
        // Obtiene el ID de la aplicación delegada desde el DTO
        var delegatedApplicationId = dto.getDelegatedApplicationId();

        // Busca la aplicación delegada asociada a la licencia
        return sf.withSession(session ->
                session.createNamedQuery("DelegatedApplication.findByIdAndUserId", DelegatedApplication.class)
                        .setParameter("userId", identity.getPrincipal().getName())
                        .setParameter("id", delegatedApplicationId)
                        .getSingleResultOrNull()
                        .onItem().ifNull().failWith(() -> new BadRequestException("No se encontró la aplicacion delegada"))
                        .invoke(application -> validCustomValidations(application, entity))
                        .invoke(entity::setDelegatedApplication)
                        .call(this::validLicenceCount)
                        .replaceWithVoid()
        );
    }

    public Uni<DelegatedLicence> findEntity(Long id) {
        Supplier<NotFoundException> onNotFound = () -> new NotFoundException("No se encontró la licencia delegada");
        return sf.withSession(session -> {
                    if (identity.hasRole("admin")) {
                        return session.find(DelegatedLicence.class, id)
                                .onItem().ifNull().failWith(onNotFound);
                    }
                    var userId = identity.getPrincipal().getName();
                    return session.createNamedQuery("DelegatedLicence.findByIdAndUserId", DelegatedLicence.class)
                            .setParameter("id", id)
                            .setParameter("userId", userId)
                            .getSingleResultOrNull()
                            .onItem().ifNull().failWith(onNotFound);
                }
        );
    }

    private void validCustomValidations(DelegatedApplication delegatedApplication, DelegatedLicence delegatedLicence) {
        var customVerifiers = delegatedApplication.getCustomVerifiersSchema();
        if (customVerifiers == null || customVerifiers.isEmpty()) {
            return;
        }

        var schema = SchemaLoader.load(customVerifiers);
        var verifiers = delegatedLicence.getCustomVerifications();

        if (verifiers == null) {
            verifiers = new JSONObject();
        }

        try {
            schema.validate(verifiers);
        } catch (ValidationException e) {
            throw new BadRequestException("Las verificaciones personalizadas no cumplen el esquema definido: " + e.getMessage());
        }
    }

    private Uni<?> validLicenceCount(DelegatedApplication delegatedApplication) {
        var max = delegatedApplication.getMaxLicences();
        if (max == null) {
            return Uni.createFrom().voidItem();
        }
        return sf.withSession(session ->
                session.createNamedQuery("DelegatedLicence.countByDelegatedApplicationId", Long.class)
                        .setParameter("daId", delegatedApplication.getId())
                        .getSingleResult()
                        .invoke(Unchecked.consumer(count -> {
                            if (count >= max) {
                                throw new BadRequestException("Se ha alcanzado el número máximo de licencias para esta delegación");
                            }
                        }))
        );
    }
}
