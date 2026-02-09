package com.peluware.licensingfy.verifiers;

import com.peluware.licensingfy.schemas.VerificationResult;
import com.peluware.licensingfy.schemas.VerificationContext;
import jakarta.enterprise.context.ApplicationScoped;
import org.everit.json.schema.Schema;
import org.everit.json.schema.StringSchema;

@ApplicationScoped
public class MinAppVersionVerifier implements LicenceVerifier {

    private final Schema schema = StringSchema.builder()
            .pattern("^\\d+(\\.\\d+)*$") // formato de versión tipo 1.2.3
            .build();

    @Override
    public VerificationResult verify(Object value, VerificationContext context) {
        if (value == null) {
            return VerificationResult.invalid("VERSION_NOT_DEFINED");
        }

        String licenseVersion = (String) value; // versión mínima definida en la licencia
        String currentVersion = (String) context.getProperties().get("app_version");

        if (currentVersion == null) {
            return VerificationResult.invalid("APP_VERSION_NOT_PROVIDED");
        }

        return compareVersions(currentVersion, licenseVersion) >= 0
                ? VerificationResult.valid()
                : VerificationResult.invalid("VERSION_TOO_LOW");
    }

    private int compareVersions(String v1, String v2) {
        var parts1 = v1.split("\\.");
        var parts2 = v2.split("\\.");

        int length = Math.max(parts1.length, parts2.length);
        for (int i = 0; i < length; i++) {
            int p1 = i < parts1.length ? Integer.parseInt(parts1[i]) : 0;
            int p2 = i < parts2.length ? Integer.parseInt(parts2[i]) : 0;
            if (p1 != p2) return p1 - p2;
        }
        return 0;
    }

    @Override
    public String getId() {
        return "min_app_version";
    }

    @Override
    public String getDescription() {
        return "Verifica que la aplicación cumpla con la versión mínima requerida por la licencia.";
    }

    @Override
    public Schema getSchema() {
        return schema;
    }
}
