package com.peluware.licensingfy.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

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

    private Map<String, Object> customVerifiersSchema;

    @NotNull
    private Long applicationId;
}
