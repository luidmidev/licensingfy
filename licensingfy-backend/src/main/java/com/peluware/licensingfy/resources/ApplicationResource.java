package com.peluware.licensingfy.resources;

import com.peluware.domain.Page;
import com.peluware.licensingfy.dto.request.ApplicationRequest;
import com.peluware.licensingfy.dto.request.QueryParams;
import com.peluware.licensingfy.dto.response.ApplicationResponse;
import com.peluware.licensingfy.providers.ApplicationProvider;
import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.jboss.resteasy.reactive.RestPath;

@Path("/applications")
public class ApplicationResource {

    private final ApplicationProvider provider;

    public ApplicationResource(ApplicationProvider provider) {
        this.provider = provider;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<Page<ApplicationResponse>> page(@BeanParam QueryParams params) {
        return provider.page(params.getSearch(), params.getQuery(), params.getPagination(), params.getSort());
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<ApplicationResponse> find(@RestPath("id") Long id) {
        return provider.find(id);
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<ApplicationResponse> create(ApplicationRequest request) {
        return provider.create(request);
    }


    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<ApplicationResponse> update(@RestPath("id") Long id, ApplicationRequest request) {
        return provider.update(id, request);
    }


    @DELETE
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<Void> delete(@RestPath("id") Long id) {
        return provider.delete(id);
    }
}
