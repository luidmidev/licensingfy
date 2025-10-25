package com.peluware.licensingfy.dto.response;

import lombok.Data;

import java.util.Map;

@Data
public class DelegatedApplicationResponse {
    private long id;
    private String name;
    private String userId;
    private String description;
    private boolean active;
    private Integer maxLicences;
    private Map<String, Object> customVerifiersSchema;
    private ApplicationResponse application;
}
