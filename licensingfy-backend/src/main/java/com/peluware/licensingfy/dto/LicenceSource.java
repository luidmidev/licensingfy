package com.peluware.licensingfy.dto;

import com.peluware.licensingfy.schemas.entities.DelegatedLicence;
import com.peluware.licensingfy.schemas.entities.DirectLicence;
import com.peluware.licensingfy.schemas.entities.Licence;

public enum LicenceSource {
    DIRECT(DirectLicence.class),
    DELEGATED(DelegatedLicence.class);

    private final Class<? extends Licence> licenceClass;

    LicenceSource(Class<? extends Licence> licenceClass) {
        this.licenceClass = licenceClass;
    }

    public static LicenceSource of(Licence licence) {
        for (var value : LicenceSource.values()) {
            if (value.licenceClass.equals(licence.getClass())) {
                return value;
            }
        }
        return null;
    }
}
