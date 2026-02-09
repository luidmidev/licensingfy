package com.peluware.licensingfy.dto.request;

import com.peluware.licensingfy.schemas.RateVerificationTimeUnit;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.json.JSONObject;

import java.time.Instant;
import java.util.Map;

@Data
public abstract class LicenceRequest {

    @NotBlank
    private String name;

    @NotNull
    private boolean active;

    @NotBlank
    private String notes;

    @NotBlank
    private String issuedTo;

    @Future
    private Instant expirationDate;

    @Valid
    private RateVerification rateVerification;

    @Schema(implementation = Map.class)
    private JSONObject verifications;

    @Data
    public static class RateVerification {

        @NotNull
        @Positive
        private int max;

        @NotNull
        private RateVerificationTimeUnit timeUnit;

    }
}
