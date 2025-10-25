package com.peluware.licensingfy.dto.request;

import com.peluware.licensingfy.models.RateVerificationTimeUnit;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.Instant;
import java.util.Map;

//@JsonTypeInfo(
//        use = JsonTypeInfo.Id.NAME,         // identificador el tipo
//        include = JsonTypeInfo.As.PROPERTY, // Dónde agregar info en JSON
//        property = "type"                   // Nombre de la propiedad que indica el tipo
//)
//@JsonSubTypes({
//        @JsonSubTypes.Type(value = DirectLicenceRequest.class, name = "direct"),
//        @JsonSubTypes.Type(value = DelegatedLicenceRequest.class, name = "delegated")
//})
//@Schema(
//        description = "Base schema for licences",
//        oneOf = {DirectLicenceRequest.class, DelegatedLicenceRequest.class},
//        discriminatorProperty = "type",
//        discriminatorMapping = {
//                @DiscriminatorMapping(value = "direct", schema = DirectLicenceRequest.class),
//                @DiscriminatorMapping(value = "delegated", schema = DelegatedLicenceRequest.class)
//        }
//)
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

    @NotBlank
    private String scope;

    @Valid
    private RateVerification rateVerification;

    private Map<String, Object> customVerifications;

    @Data
    public static class RateVerification {

        @NotNull
        @Positive
        private int max;

        @NotNull
        private RateVerificationTimeUnit timeUnit;

    }
}
