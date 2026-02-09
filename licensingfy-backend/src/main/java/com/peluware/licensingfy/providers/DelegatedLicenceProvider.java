package com.peluware.licensingfy.providers;


import com.peluware.domain.Page;
import com.peluware.domain.Pagination;
import com.peluware.domain.Sort;
import com.peluware.freddy.cruder.hibernate.reactive.HibernateCrudProvider;
import com.peluware.licensingfy.dto.request.DelegatedLicenceRequest;
import com.peluware.licensingfy.dto.response.LicenceResponse;
import com.peluware.licensingfy.mappers.LicenceMapper;
import com.peluware.licensingfy.schemas.entities.*;
import com.peluware.licensingfy.utils.UniUtils;
import com.peluware.omnisearch.hibernate.reactive.HibernateOmniSearch;
import io.quarkus.security.identity.SecurityIdentity;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.unchecked.Unchecked;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import org.everit.json.schema.ValidationException;
import org.everit.json.schema.loader.SchemaLoader;
import org.hibernate.reactive.mutiny.Mutiny;
import org.json.JSONObject;

import java.util.function.Supplier;

import static com.peluware.licensingfy.utils.RSQL.and;
import static com.peluware.licensingfy.utils.RSQL.eq;

@Singleton
@RolesAllowed("**")
public class DelegatedLicenceProvider extends HibernateCrudProvider<DelegatedLicence, Long, DelegatedLicenceRequest, LicenceResponse> {

    private final SecurityIdentity identity;
    private final LicenceMapper mapper;

    @Inject
    public DelegatedLicenceProvider(Mutiny.SessionFactory sessionFactory, HibernateOmniSearch omniSearch, SecurityIdentity identity, LicenceMapper mapper) {
        super(sessionFactory, omniSearch, DelegatedLicence.class);
        this.identity = identity;
        this.mapper = mapper;
    }

    @Override
    protected Uni<Void> mapInput(DelegatedLicenceRequest request, DelegatedLicence entity, boolean isNew) {
        return mapper.mapInput(request, entity, isNew)
                .onItem().call(() -> setDelegatedApplicationInEntity(entity, request));
    }

    @Override
    protected Uni<LicenceResponse> mapOutput(DelegatedLicence entity) {
        return mapper.mapOutput(entity);
    }

    @Override
    protected Uni<Page<DelegatedLicence>> internalPage(String search, String query, Pagination pagination, Sort sort) {
        return super.internalPage(search, query, pagination, sort)
                .onItem().call(page -> {
                    var unis = page.<Supplier<Uni<Void>>>map((licence) -> licence::fetchRelationships);
                    return UniUtils.chained(unis.getContent());
                });
    }

    @Override
    public Uni<DelegatedLicence> internalFind(Long id) {
        Supplier<NotFoundException> onNotFound = () -> new NotFoundException("No se encontró la licencia delegada");
        return sessionFactory.withSession(session -> {
                    if (identity.hasRole("admin")) {
                        return session.find(DelegatedLicence.class, id)
                                .onItem().ifNull().failWith(onNotFound)
                                .onItem().call(DelegatedLicence::fetchRelationships);
                    }
                    var userId = identity.getPrincipal().getName();
                    return session.createNamedQuery("DelegatedLicence.findByIdAndUserId", DelegatedLicence.class)
                            .setParameter("id", id)
                            .setParameter("userId", userId)
                            .getSingleResultOrNull()
                            .onItem().ifNull().failWith(onNotFound)
                            .onItem().call(DelegatedLicence::fetchRelationships);
                }
        );
    }


    @Override
    protected String applyQueryPolicies(String query) {
        // Los usuarios no admin solo pueden ver sus propias delegaciones
        return identity.hasRole("admin")
                ? query
                : and(query, eq("delegatedApplication.userId", identity.getPrincipal().getName()));

    }


    private Uni<Void> setDelegatedApplicationInEntity(DelegatedLicence entity, DelegatedLicenceRequest dto) {
        // Obtiene el ID de la aplicación delegada desde el DTO
        var delegatedApplicationId = dto.getDelegatedApplicationId();

        // Busca la aplicación delegada asociada a la licencia
        return sessionFactory.withSession(session ->
                session.createNamedQuery("DelegatedApplication.findByIdAndUserId", DelegatedApplication.class)
                        .setParameter("userId", identity.getPrincipal().getName())
                        .setParameter("id", delegatedApplicationId)
                        .getSingleResultOrNull()
                        .onItem().ifNull().failWith(() -> new BadRequestException("No se encontró la aplicacion delegada"))
                        .invoke(application -> checkVerifications(application, entity))
                        .invoke(entity::setDelegatedApplication)
                        .call(this::validLicenceCount)
                        .replaceWithVoid()
        );
    }

    private Uni<?> validLicenceCount(DelegatedApplication delegatedApplication) {
        var max = delegatedApplication.getMaxLicences();
        if (max == null) {
            return Uni.createFrom().voidItem();
        }
        return sessionFactory.withSession(session ->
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

    private void checkVerifications(DelegatedApplication delegatedApplication, DelegatedLicence entity) {
        var verificationSchema = delegatedApplication.getVerificationSchema();
        if (verificationSchema == null || verificationSchema.isEmpty()) {
            return;
        }

        var schema = SchemaLoader.load(new JSONObject(verificationSchema));
        var verifications = entity.getVerifications();

        if (verifications == null) {
            verifications = new JSONObject();
        }

        try {
            schema.validate(verifications);
        } catch (ValidationException e) {
            throw new BadRequestException("Las verificaciones personalizadas no cumplen el esquema definido: " + e.getMessage());
        }
    }

}
