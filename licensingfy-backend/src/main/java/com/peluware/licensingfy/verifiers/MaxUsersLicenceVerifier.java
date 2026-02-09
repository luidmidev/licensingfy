package com.peluware.licensingfy.verifiers;

import com.peluware.licensingfy.schemas.VerificationResult;
import com.peluware.licensingfy.schemas.VerificationContext;
import jakarta.enterprise.context.ApplicationScoped;
import org.everit.json.schema.NumberSchema;
import org.everit.json.schema.Schema;

@ApplicationScoped
public class MaxUsersLicenceVerifier implements LicenceVerifier {

    private final Schema schema = NumberSchema.builder()
            .minimum(1)
            .maximum(10000)
            .requiresInteger(true)
            .build();

    @Override
    public VerificationResult verify(Object value, VerificationContext context) {
        var maxUsers = ((Number) value).intValue();
        var currentUsers = context.getProperty("current_users", Integer.class);
        return currentUsers <= maxUsers
                ? VerificationResult.valid()
                : VerificationResult.invalid("USERS_EXCEEDED");
    }

    @Override
    public String getId() {
        return "max_users";
    }

    @Override
    public String getDescription() {
        return "Verifica que el número de usuarios no exceda el máximo permitido según la licencia.";
    }

    @Override
    public Schema getSchema() {
        return schema;
    }


}
