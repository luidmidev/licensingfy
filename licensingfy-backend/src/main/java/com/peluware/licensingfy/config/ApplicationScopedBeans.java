package com.peluware.licensingfy.config;

import com.peluware.omnisearch.hibernate.reactive.HibernateOmniSearch;
import cz.jirutka.rsql.parser.RSQLParser;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.Produces;
import org.hibernate.reactive.mutiny.Mutiny;

public record ApplicationScopedBeans(Mutiny.SessionFactory sessionFactory) {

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
}
