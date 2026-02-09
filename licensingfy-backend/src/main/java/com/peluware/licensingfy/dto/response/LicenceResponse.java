package com.peluware.licensingfy.dto.response;

import com.peluware.licensingfy.dto.LicenceSource;
import com.peluware.licensingfy.schemas.RateVerificationTimeUnit;
import lombok.Data;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.json.JSONObject;

import java.time.Instant;
import java.util.Map;

@Data
public class LicenceResponse {

    private long id;

    private LicenceSource source;

    private String key;

    private String name;

    private boolean active;

    private String notes;

    private String issuedTo;

    private Instant generationDate;

    private Instant expirationDate;

    private RateVerification rateVerification;

    @Schema(implementation = Map.class)
    private JSONObject verifications;

    private ApplicationResponse application;

    @Data
    public static class RateVerification {

        private int max;

        private int current;

        private RateVerificationTimeUnit timeUnit;
    }
}
