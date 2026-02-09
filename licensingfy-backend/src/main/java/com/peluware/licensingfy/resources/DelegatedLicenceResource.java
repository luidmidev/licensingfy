package com.peluware.licensingfy.resources;

import com.peluware.domain.Page;
import com.peluware.licensingfy.dto.request.DelegatedLicenceRequest;
import com.peluware.licensingfy.dto.request.QueryParams;
import com.peluware.licensingfy.dto.response.LicenceResponse;
import com.peluware.licensingfy.providers.DelegatedLicenceProvider;
import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.jboss.resteasy.reactive.RestPath;

@Path("/licences/delegated")
public class DelegatedLicenceResource {

    private final DelegatedLicenceProvider provider;

    public DelegatedLicenceResource(DelegatedLicenceProvider provider) {
        this.provider = provider;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<Page<LicenceResponse>> page(@BeanParam QueryParams params) {
        return provider.page(params.getSearch(), params.getQuery(), params.getPagination(), params.getSort());
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<LicenceResponse> find(@RestPath("id") Long id) {
        return provider.find(id);
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<LicenceResponse> create(DelegatedLicenceRequest request) {
        return provider.create(request);
    }

    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<LicenceResponse> update(@RestPath("id") Long id, DelegatedLicenceRequest request) {
        return provider.update(id, request);
    }

    @DELETE
    @Path("/{id}")
    public Uni<Void> delete(@RestPath("id") Long id) {
        return provider.delete(id);
    }
}