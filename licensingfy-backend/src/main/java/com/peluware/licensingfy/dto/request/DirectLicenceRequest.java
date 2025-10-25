package com.peluware.licensingfy.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class DirectLicenceRequest extends LicenceRequest {

    @NotNull
    private long applicationId;

}
