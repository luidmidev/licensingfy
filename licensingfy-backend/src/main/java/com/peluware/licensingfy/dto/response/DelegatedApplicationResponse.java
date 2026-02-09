package com.peluware.licensingfy.dto.response;

import lombok.Data;

@Data
public class DelegatedApplicationResponse {
    private long id;
    private String name;
    private String userId;
    private String description;
    private boolean active;
    private Integer maxLicences;
    private String verificationSchema;
    private ApplicationResponse application;
}
