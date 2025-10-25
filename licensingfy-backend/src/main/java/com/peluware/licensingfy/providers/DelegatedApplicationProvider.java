package com.peluware.licensingfy.providers;

import com.peluware.domain.Page;
import com.peluware.licensingfy.dto.request.DelegatedApplicationRequest;
import com.peluware.licensingfy.dto.request.QueryParams;
import com.peluware.licensingfy.dto.response.DelegatedApplicationResponse;
import com.peluware.licensingfy.mappers.DelegatedApplicationMapper;
import com.peluware.licensingfy.models.entities.Application;
import com.peluware.licensingfy.models.entities.DelegatedApplication;
import com.peluware.licensingfy.utils.PageUtils;
import com.peluware.omnisearch.hibernate.reactive.HibernateOmniSearch;
import io.quarkus.security.Authenticated;
import io.quarkus.security.identity.SecurityIdentity;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.unchecked.Unchecked;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.NotFoundException;
import org.hibernate.reactive.mutiny.Mutiny;

import java.util.function.Supplier;

import static com.peluware.licensingfy.utils.RSQL.and;
import static com.peluware.licensingfy.utils.RSQL.eq;

@ApplicationScoped
public class DelegatedApplicationProvider {

    private final Mutiny.SessionFactory sf;
    private final HibernateOmniSearch os;
    private final SecurityIdentity identity;
    private final DelegatedApplicationMapper mapper;

    public DelegatedApplicationProvider(Mutiny.SessionFactory sf, HibernateOmniSearch os, SecurityIdentity identity, DelegatedApplicationMapper mapper) {
        this.sf = sf;
        this.os = os;
        this.identity = identity;
        this.mapper = mapper;
    }

    @Authenticated
    public Uni<Page<DelegatedApplicationResponse>> page(@NotNull @Valid QueryParams params) {
        var searchOptions = params.toOmniSearchOptions();

        // Filtramos las delegaciones por el usuario actual
        if (!identity.hasRole("admin")) {
            var query = searchOptions.getQuery();
            var userId = identity.getPrincipal().getName();
            searchOptions.query(and(
                    query,
                    eq("userId", userId)
            ));
        }

        return os.page(DelegatedApplication.class, searchOptions)
                .map(page -> PageUtils.map(page, mapper::toResponse));
    }


    @Authenticated
    public Uni<DelegatedApplicationResponse> find(@NotNull Long id) {
        return findEntity(id)
                .map(mapper::toResponse);
    }

    @RolesAllowed("admin")
    public Uni<DelegatedApplicationResponse> create(@NotNull @Valid DelegatedApplicationRequest request) {
        return sf.withTransaction((session, _) ->
                Uni.createFrom().item(new DelegatedApplication())
                        .invoke(entity -> mapper.toEntity(request, entity))
                        .call(entity -> setApplication(request, entity))
                        .call(session::persist)
                        .map(mapper::toResponse)
        );
    }

    @RolesAllowed("admin")
    public Uni<DelegatedApplicationResponse> update(@NotNull Long id, @NotNull @Valid DelegatedApplicationRequest request) {
        return sf.withTransaction((session, _) ->
                findEntity(id)
                        .invoke(entity -> mapper.toEntity(request, entity))
                        .flatMap(session::merge)
                        .map(mapper::toResponse)
        );
    }


    @RolesAllowed("admin")
    public Uni<Void> delete(@NotNull Long id) {
        return sf.withTransaction((session, _) ->
                findEntity(id)
                        .call(entity -> checkLicences(session, entity))
                        .flatMap(session::remove)
                        .replaceWithVoid()
        );
    }

    private Uni<DelegatedApplication> findEntity(Long id) {
        Supplier<NotFoundException> onNotFound = () -> new NotFoundException("No se encontró la licencia delegada");
        return sf.withSession(session -> {
            if (identity.hasRole("admin")) {
                return session.find(DelegatedApplication.class, id)
                        .onItem().ifNull().failWith(onNotFound);
            }
            var userId = identity.getPrincipal().getName();
            return session.createNamedQuery("DelegatedApplication.findByIdAndUserId", DelegatedApplication.class)
                    .setParameter("id", id)
                    .setParameter("userId", userId)
                    .getSingleResult()
                    .onItem().ifNull().failWith(onNotFound);
        });
    }

    private Uni<Void> setApplication(DelegatedApplicationRequest dto, DelegatedApplication entity) {
        return sf.withSession(session ->
                session.find(Application.class, dto.getApplicationId())
                        .onItem().ifNull().failWith(() -> new NotFoundException("No se encontró la aplicación"))
                        .invoke(entity::setApplication)
                        .replaceWithVoid()
        );
    }

    private Uni<?> checkLicences(Mutiny.Session session, DelegatedApplication entity) {
        return session.createNamedQuery("DelegatedLicence.countByDelegatedApplicationId", Long.class)
                .setParameter("daId", entity.getId())
                .getSingleResult()
                .invoke(Unchecked.consumer(count -> {
                    if (count > 0) {
                        throw new NotFoundException("No se puede eliminar la delegación porque existen licencias asociadas a ella.");
                    }
                }));
    }
}
