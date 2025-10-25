package com.peluware.licensingfy.providers;

import com.peluware.licensingfy.verifiers.CustomVerifierManager;
import com.peluware.licensingfy.dto.request.LicenceVerificationRequest;
import com.peluware.licensingfy.models.VerificationResult;
import com.peluware.licensingfy.models.VerificationContext;
import com.peluware.licensingfy.models.entities.Licence;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.reactive.mutiny.Mutiny;
import org.json.JSONObject;

import java.time.Instant;
import java.util.Objects;

@Slf4j
@RequiredArgsConstructor
@ApplicationScoped
public class LicenceVerificationProvider {

    private final Mutiny.SessionFactory sf;
    private final CustomVerifierManager customVerifierManager;

    public Uni<VerificationResult> verify(@Valid LicenceVerificationRequest verification) {
        return sf.withTransaction(session -> session
                        .createNamedQuery("Licence.findByKey", Licence.class)
                        .setParameter("key", verification.getLicenceKey())
                        .getSingleResultOrNull()
                        .flatMap(licence -> {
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
                .onFailure().recoverWithItem(LicenceVerificationProvider::getVerificationResultFauled);
    }


    private VerificationResult validateLicence(Licence licence, LicenceVerificationRequest verification) {
        if (licence == null) return VerificationResult.invalid("LICENSE_NOT_FOUND");
        if (!licence.isActive()) return VerificationResult.invalid("LICENSE_INACTIVE");

        var expiry = licence.getExpirationDate();
        if (expiry != null && expiry.isBefore(Instant.now())) {
            return VerificationResult.invalid("LICENSE_EXPIRED");
        }

        var scope = licence.getScope();
        if (scope != null && !Objects.equals(scope, verification.getScope())) {
            return VerificationResult.invalid("INVALID_SCOPE");
        }

        var rate = licence.getRateVerification();
        if (rate != null && rate.getCurrent() >= rate.getMax()) {
            return VerificationResult.invalid("RATE_LIMIT_EXCEEDED");
        }

        // Verificadores personalizados
        var custom = licence.getCustomVerifications();
        if (custom != null && !custom.isEmpty()) {
            var customResult = runCustomVerifiers(custom, verification);
            if (!customResult.isValid()) return customResult;
        }

        return VerificationResult.valid();
    }


    private VerificationResult runCustomVerifiers(JSONObject custom, LicenceVerificationRequest verification) {
        var map = custom.toMap();

        var context = new VerificationContext();
        context.setLicenceKey(verification.getLicenceKey());
        context.setProperties(verification.getProperties());

        for (var entry : map.entrySet()) {
            var verifier = customVerifierManager.getVerifier(entry.getKey());
            if (verifier == null) {
                log.warn("No custom verifier found for id: {}", entry.getKey());
                return VerificationResult.invalid("CUSTOM_VERIFIER_NOT_FOUND");
            }

            var result = verifier.verify(entry.getValue(), context);
            if (!result.isValid()) {
                return result;
            }
        }

        return VerificationResult.valid();
    }

    private static VerificationResult getVerificationResultFauled(Throwable ex) {
        log.error("Verification failed", ex);
        return VerificationResult.invalid("VERIFICATION_FAILED");
    }

}
