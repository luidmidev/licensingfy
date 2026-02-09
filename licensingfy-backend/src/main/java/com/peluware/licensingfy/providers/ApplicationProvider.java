package com.peluware.licensingfy.providers;

import com.peluware.freddy.cruder.hibernate.reactive.HibernateCrudProvider;
import com.peluware.freddy.cruder.reactive.mutiny.MutinyCrudEvents;
import com.peluware.licensingfy.dto.request.ApplicationRequest;
import com.peluware.licensingfy.dto.response.ApplicationResponse;
import com.peluware.licensingfy.mappers.ApplicationMapper;
import com.peluware.licensingfy.schemas.entities.Application;
import com.peluware.licensingfy.utils.UniUtils;
import com.peluware.omnisearch.hibernate.reactive.HibernateOmniSearch;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.unchecked.Unchecked;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Singleton;
import jakarta.ws.rs.BadRequestException;
import org.hibernate.reactive.mutiny.Mutiny;

@Singleton
@RolesAllowed("admin")
public class ApplicationProvider extends HibernateCrudProvider<Application, Long, ApplicationRequest, ApplicationResponse> {

    private final ApplicationMapper mapper;

    public ApplicationProvider(Mutiny.SessionFactory sessionFactory, HibernateOmniSearch omniSearch, ApplicationMapper mapper) {
        super(sessionFactory, omniSearch, Application.class);
        this.mapper = mapper;
    }

    @Override
    protected Uni<Void> mapInput(ApplicationRequest applicationRequest, Application application, boolean isNew) {
        return mapper.mapInput(applicationRequest, application, isNew);
    }

    @Override
    protected Uni<ApplicationResponse> mapOutput(Application application) {
        return mapper.mapOutput(application);
    }

    @Override
    protected MutinyCrudEvents<Application, Long, ApplicationRequest> registerEvents() {
        return new MutinyCrudEvents<>() {
            @Override
            public Uni<Void> onBeforeDelete(Application application) {
                return UniUtils.chained(
                        () -> assertNotApplicationDelegations(application),
                        () -> assertNotLicences(application)
                );
            }
        };
    }

    private Uni<?> assertNotApplicationDelegations(Application application) {
        return sessionFactory.withSession(session ->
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

    private Uni<?> assertNotLicences(Application application) {
        return sessionFactory.withSession(session -> UniUtils.chained(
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
