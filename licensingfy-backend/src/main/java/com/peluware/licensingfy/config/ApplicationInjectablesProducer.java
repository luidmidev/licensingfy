package com.peluware.licensingfy.config;

import com.peluware.licensingfy.config.properties.KeycloakAdminConfig;
import com.peluware.omnisearch.hibernate.reactive.HibernateOmniSearch;
import cz.jirutka.rsql.parser.RSQLParser;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import org.hibernate.reactive.mutiny.Mutiny;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;

public record ApplicationInjectablesProducer(Mutiny.SessionFactory sessionFactory, KeycloakAdminConfig adminConfig) {

    @Produces
    @ApplicationScoped
    HibernateOmniSearch hibernateOmniSearch() {
        return new HibernateOmniSearch(sessionFactory);
    }

    @Produces
    @ApplicationScoped
    RSQLParser rsqlParser() {
        return new RSQLParser();
    }

    @Produces
    @ApplicationScoped
    Keycloak produceKeycloakAdminClient() {
        var builder = KeycloakBuilder.builder()
                .serverUrl(adminConfig.url())
                .realm(adminConfig.realm())
                .clientId(adminConfig.clientId());

        if (adminConfig.clientSecret().isPresent()) {
            builder
                    .clientSecret(adminConfig.clientSecret().get())
                    .grantType("client_credentials");

        } else {
            builder
                    .username(adminConfig.username().orElseThrow())
                    .password(adminConfig.password().orElseThrow())
                    .grantType("password");
        }

        return builder.build();
    }
}
