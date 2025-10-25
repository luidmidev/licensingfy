package com.peluware.licensingfy.dto;

import com.peluware.licensingfy.models.entities.DelegatedLicence;
import com.peluware.licensingfy.models.entities.DirectLicence;
import com.peluware.licensingfy.models.entities.Licence;

public enum LicenceSource {
    DIRECT(DirectLicence.class),
    DELEGATED(DelegatedLicence.class);

    private final Class<? extends Licence> licenceClass;

    LicenceSource(Class<? extends Licence> licenceClass) {
        this.licenceClass = licenceClass;
    }

    public static LicenceSource of(Licence licence) {
        for (var licenceSource : LicenceSource.values()) {
            if (licenceSource.licenceClass.equals(licence.getClass())) {
                return licenceSource;
            }
        }
        return null;
    }
}
