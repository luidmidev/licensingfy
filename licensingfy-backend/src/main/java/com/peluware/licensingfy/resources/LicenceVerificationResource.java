package com.peluware.licensingfy.resources;

import com.peluware.licensingfy.dto.request.LicenceVerificationRequest;
import com.peluware.licensingfy.schemas.VerificationResult;
import com.peluware.licensingfy.providers.LicenceVerificationProvider;
import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/licences/verification")
public class LicenceVerificationResource {

    private final LicenceVerificationProvider service;

    public LicenceVerificationResource(LicenceVerificationProvider service) {
        this.service = service;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<VerificationResult> verify(LicenceVerificationRequest request) {
        return service.verify(request);
    }

}
