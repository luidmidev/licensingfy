package com.peluware.licensingfy.providers;

import com.peluware.domain.Page;
import com.peluware.licensingfy.dto.request.ApplicationRequest;
import com.peluware.licensingfy.dto.request.QueryParams;
import com.peluware.licensingfy.dto.response.ApplicationResponse;
import com.peluware.licensingfy.mappers.ApplicationMapper;
import com.peluware.licensingfy.models.entities.Application;
import com.peluware.licensingfy.utils.PageUtils;
import com.peluware.licensingfy.utils.UniUtils;
import com.peluware.omnisearch.hibernate.reactive.HibernateOmniSearch;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.unchecked.Unchecked;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import org.hibernate.reactive.mutiny.Mutiny;

@ApplicationScoped
@RolesAllowed("admin")
public class ApplicationProvider {

    private final Mutiny.SessionFactory sf;
    private final HibernateOmniSearch os;
    private final ApplicationMapper mapper;

    public ApplicationProvider(Mutiny.SessionFactory sf, HibernateOmniSearch os, ApplicationMapper mapper) {
        this.sf = sf;
        this.os = os;
        this.mapper = mapper;

    }

    public Uni<Page<ApplicationResponse>> page(@NotNull @Valid QueryParams params) {
        return os.page(Application.class, params.toOmniSearchOptions())
                .map(page -> PageUtils.map(page, mapper::toResponse));
    }

    public Uni<ApplicationResponse> find(@NotNull Long id) {
        return findEntity(id)
                .map(mapper::toResponse);
    }

    public Uni<ApplicationResponse> create(@NotNull @Valid ApplicationRequest request) {
        return sf.withTransaction((session, _) ->
                Uni.createFrom().item(new Application())
                        .invoke(entity -> mapper.toEntity(request, entity))
                        .call(session::persist)
                        .map(mapper::toResponse)
        );
    }

    public Uni<ApplicationResponse> update(@NotNull Long id, @NotNull @Valid ApplicationRequest request) {
        return sf.withTransaction((session, _) ->
                findEntity(id)
                        .invoke(entity -> mapper.toEntity(request, entity))
                        .flatMap(session::merge)
                        .map(mapper::toResponse)
        );
    }

    public Uni<Void> delete(@NotNull Long id) {
        return sf.withTransaction((session, _) ->
                findEntity(id)
                        .call(this::checkApplicationDelegations)
                        .call(this::checkLicenses)
                        .call(session::remove)
                        .replaceWithVoid()
        );
    }

    private Uni<Application> findEntity(Long id) {
        return sf.withSession(session -> session.find(Application.class, id))
                .onItem().ifNull().failWith(() -> new NotFoundException("No se encontró la applicación"));
    }

    private Uni<?> checkApplicationDelegations(Application application) {
        return sf.withSession(session ->
                session.createNamedQuery("DelegatedApplication.countByApplicationId", Long.class)
                        .setParameter("appId", application.getId())
                        .getSingleResult()
                        .invoke(Unchecked.consumer(count -> {
                            if (count > 0) {
                                throw new BadRequestException("No se puede eliminar la aplicación porque existen delegaciones asociadas a ella.");
                            }
                        }))
        );
    }

    private Uni<?> checkLicenses(Application application) {
        return sf.withSession(session -> UniUtils.chained(
                // Verificar licencias directas
                () -> session.createNamedQuery("DirectLicence.countByApplicationId", Long.class)
                        .setParameter("appId", application.getId())
                        .getSingleResult()
                        .invoke(Unchecked.consumer(count -> {
                            if (count > 0) {
                                throw new BadRequestException("No se puede eliminar la aplicación porque existen licencias asociadas a ella.");
                            }
                        })),
                // Verificar licencias delegadas
                () -> session.createNamedQuery("DelegatedLicence.countByApplicationId", Long.class)
                        .setParameter("appId", application.getId())
                        .getSingleResult()
                        .invoke(Unchecked.consumer(count -> {
                            if (count > 0) {
                                throw new BadRequestException("No se puede eliminar la aplicación porque existen licencias asociadas a ella.");
                            }
                        }))
        ));
    }
}
