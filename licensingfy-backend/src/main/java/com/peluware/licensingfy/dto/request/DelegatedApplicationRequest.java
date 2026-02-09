package com.peluware.licensingfy.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.json.JSONObject;

import java.util.Map;

@Data
public class DelegatedApplicationRequest {

    @NotNull
    @NotBlank
    private String name;

    @NotNull
    @NotBlank
    private String userId;

    @NotBlank
    private String description;

    @NotNull
    private boolean active;

    @Positive
    private Integer maxLicences;

    @NotNull
    private String verifiers;

    @NotNull
    private Long applicationId;
}
