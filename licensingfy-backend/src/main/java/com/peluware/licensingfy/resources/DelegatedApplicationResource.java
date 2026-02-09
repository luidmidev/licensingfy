package com.peluware.licensingfy.resources;

import com.peluware.domain.Page;
import com.peluware.licensingfy.dto.request.DelegatedApplicationRequest;
import com.peluware.licensingfy.dto.request.QueryParams;
import com.peluware.licensingfy.dto.response.DelegatedApplicationResponse;
import com.peluware.licensingfy.providers.DelegatedApplicationProvider;
import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.jboss.resteasy.reactive.RestPath;

@Path("/applications/delegated")
public class DelegatedApplicationResource {

    private final DelegatedApplicationProvider provider;

    public DelegatedApplicationResource(DelegatedApplicationProvider provider) {
        this.provider = provider;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<Page<DelegatedApplicationResponse>> page(@BeanParam QueryParams params) {
        return provider.page(params.getSearch(), params.getQuery(), params.getPagination(), params.getSort());
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<DelegatedApplicationResponse> find(@RestPath("id") Long id) {
        return provider.find(id);
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<DelegatedApplicationResponse> create(DelegatedApplicationRequest request) {
        return provider.create(request);
    }

    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<DelegatedApplicationResponse> update(@RestPath("id") Long id, DelegatedApplicationRequest request) {
        return provider.update(id, request);
    }

    @DELETE
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<Void> delete(@RestPath("id") Long id) {
        return provider.delete(id);
    }
}
