package com.peluware.licensingfy.verifiers;

import com.peluware.licensingfy.schemas.VerificationResult;
import com.peluware.licensingfy.schemas.VerificationContext;
import org.everit.json.schema.Schema;

public interface LicenceVerifier {

    VerificationResult verify(Object value, VerificationContext context);

    /**
     * Identificador único del verificador personalizado.
     * Debe ser único y no cambiar una vez implementado, ya que se utiliza para
     * referenciar el verificador en las licencias.
     *
     * @return El identificador del verificador.
     */
    String getId();

    String getDescription();

    Schema getSchema();
}

