package com.peluware.licensingfy.providers;

import com.peluware.licensingfy.verifiers.LicenceVerifiersManager;
import com.peluware.licensingfy.dto.request.LicenceVerificationRequest;
import com.peluware.licensingfy.schemas.VerificationResult;
import com.peluware.licensingfy.schemas.VerificationContext;
import com.peluware.licensingfy.schemas.entities.Licence;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.reactive.mutiny.Mutiny;
import org.json.JSONObject;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;

@Slf4j
@RequiredArgsConstructor
@ApplicationScoped
public class LicenceVerificationProvider {

    private final Mutiny.SessionFactory sf;
    private final LicenceVerifiersManager licenceVerifiersManager;

    public Uni<VerificationResult> verify(@Valid LicenceVerificationRequest verification) {
        return sf.withTransaction(session -> session
                        .createNamedQuery("Licence.findByKey", Licence.class)
                        .setParameter("key", verification.getLicenceKey())
                        .getSingleResultOrNull()
                        .onItem().transformToUni(licence -> {
                            // Validaciones síncronas
                            var result = validateLicence(licence, verification);
                            if (!result.isValid()) {
                                return Uni.createFrom().item(result);
                            }

                            // Incrementar contador si corresponde
                            var rate = licence.getRateVerification();
                            if (rate != null) {
                                rate.setCurrent(rate.getCurrent() + 1);
                                return session.merge(licence)
                                        .map(l -> VerificationResult.valid());
                            }

                            return Uni.createFrom().item(VerificationResult.valid());
                        }))
                .onFailure().recoverWithItem(LicenceVerificationProvider::getVerificationResultFailed);
    }


    private VerificationResult validateLicence(Licence licence, LicenceVerificationRequest verification) {
        // Verificaciones Básicas

        // Existencia
        if (licence == null) {
            return VerificationResult.invalid("LICENSE_NOT_FOUND");
        }

        // Activa
        if (!licence.isActive()) {
            return VerificationResult.invalid("LICENSE_INACTIVE");
        }

        // Expiración
        var expiry = licence.getExpirationDate();
        if (expiry != null && expiry.isBefore(Instant.now())) {
            return VerificationResult.invalid("LICENSE_EXPIRED");
        }

        // Límite de tasa
        var rate = licence.getRateVerification();
        if (rate != null && rate.getCurrent() >= rate.getMax()) {
            return VerificationResult.invalid("RATE_LIMIT_EXCEEDED");
        }

        // Verificadores Adicionales
        var verifications = licence.getVerifications();
        if (verifications != null && !verifications.isEmpty()) {
            var customResult = runCustomVerifiers(verifications.toMap(), verification);
            if (!customResult.isValid()) return customResult;
        }

        return VerificationResult.valid();
    }


    private VerificationResult runCustomVerifiers(Map<String, ?> verifications, LicenceVerificationRequest request) {

        var context = new VerificationContext();
        context.setLicenceKey(request.getLicenceKey());
        context.setProperties(request.getProperties());

        for (var entry : verifications.entrySet()) {

            var verifierId = entry.getKey();
            var value = entry.getValue();

            var verifier = licenceVerifiersManager.getVerifier(verifierId);
            if (verifier == null) {
                log.warn("No custom verifier found for id: {}", verifierId);
                return VerificationResult.invalid("CUSTOM_VERIFIER_NOT_FOUND");
            }

            var result = verifier.verify(value, context);
            if (!result.isValid()) {
                return result;
            }
        }

        return VerificationResult.valid();
    }

    private static VerificationResult getVerificationResultFailed(Throwable ex) {
        log.error("Verification failed", ex);
        return VerificationResult.invalid("VERIFICATION_FAILED");
    }

}
