package com.peluware.licensingfy.providers;

import com.peluware.freddy.cruder.hibernate.reactive.HibernateCrudProvider;
import com.peluware.freddy.cruder.reactive.mutiny.MutinyCrudEvents;
import com.peluware.licensingfy.dto.request.DelegatedApplicationRequest;
import com.peluware.licensingfy.dto.response.DelegatedApplicationResponse;
import com.peluware.licensingfy.mappers.DelegatedApplicationMapper;
import com.peluware.licensingfy.schemas.entities.DelegatedApplication;
import com.peluware.omnisearch.hibernate.reactive.HibernateOmniSearch;
import io.quarkus.security.identity.SecurityIdentity;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.unchecked.Unchecked;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.ws.rs.NotFoundException;
import org.hibernate.reactive.mutiny.Mutiny;

import java.util.function.Supplier;

import static com.peluware.licensingfy.utils.RSQL.and;
import static com.peluware.licensingfy.utils.RSQL.eq;

@Singleton
@RolesAllowed("**")
public class DelegatedApplicationProvider extends HibernateCrudProvider<DelegatedApplication, Long, DelegatedApplicationRequest, DelegatedApplicationResponse> {

    private final SecurityIdentity identity;
    private final DelegatedApplicationMapper mapper;

    @Inject
    public DelegatedApplicationProvider(Mutiny.SessionFactory sessionFactory, HibernateOmniSearch omniSearch, SecurityIdentity identity, DelegatedApplicationMapper mapper) {
        super(sessionFactory, omniSearch, DelegatedApplication.class);
        this.identity = identity;
        this.mapper = mapper;
    }

    @Override
    protected Uni<Void> mapInput(DelegatedApplicationRequest request, DelegatedApplication entity, boolean isNew) {
        return mapper.mapInput(request, entity, isNew);
    }

    @Override
    protected Uni<DelegatedApplicationResponse> mapOutput(DelegatedApplication entity) {
        return mapper.mapOutput(entity);
    }

    @Override
    protected Uni<DelegatedApplication> internalFind(Long id) {
        Supplier<NotFoundException> onNotFound = () -> new NotFoundException("No se encontró la licencia delegada");
        return sessionFactory.withSession(session -> {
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

    private Uni<Void> assetNotLicences(Mutiny.Session session, DelegatedApplication entity) {
        return session.createNamedQuery("DelegatedLicence.countByDelegatedApplicationId", Long.class)
                .setParameter("daId", entity.getId())
                .getSingleResult()
                .invoke(Unchecked.consumer(count -> {
                    if (count > 0) {
                        throw new NotFoundException("No se puede eliminar la delegación porque existen licencias asociadas a ella.");
                    }
                }))
                .replaceWithVoid();
    }

    @Override
    protected String applyQueryPolicies(String query) {
        // Los usuarios no admin solo pueden ver sus propias delegaciones
        return identity.hasRole("admin")
                ? query
                : and(query, eq("userId", identity.getPrincipal().getName()));

    }


    @Override
    protected MutinyCrudEvents<DelegatedApplication, Long, DelegatedApplicationRequest> registerEvents() {
        return new MutinyCrudEvents<>() {
            @Override
            public Uni<Void> onBeforeDelete(DelegatedApplication delegatedApplication) {
                return sessionFactory.withSession(session -> assetNotLicences(session, delegatedApplication));
            }
        };
    }
}
