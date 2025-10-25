package com.peluware.licensingfy.verifiers;

import com.peluware.licensingfy.models.VerificationResult;
import com.peluware.licensingfy.models.VerificationContext;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.Getter;
import org.everit.json.schema.NumberSchema;
import org.everit.json.schema.Schema;

@ApplicationScoped
public class MaxUsersCustomVerifier implements CustomVerifier {

    private final Schema schema = NumberSchema.builder()
            .minimum(1)
            .maximum(10000)
            .requiresInteger(true)
            .build();

    @Override
    public VerificationResult verify(Object value, VerificationContext context) {
        var maxUsers = ((Number) value).intValue();
        var currentUsers = (Integer) context.getProperties().get("current_users");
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
