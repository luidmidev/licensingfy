package com.peluware.licensingfy.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class DelegatedLicenceRequest extends LicenceRequest {

    @NotNull
    private long delegatedApplicationId;

}
