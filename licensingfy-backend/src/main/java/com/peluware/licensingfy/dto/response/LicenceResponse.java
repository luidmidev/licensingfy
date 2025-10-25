package com.peluware.licensingfy.dto.response;

import com.peluware.licensingfy.dto.LicenceSource;
import lombok.Data;

import java.time.Instant;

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
    private String scope;
    private ApplicationResponse application;
}
