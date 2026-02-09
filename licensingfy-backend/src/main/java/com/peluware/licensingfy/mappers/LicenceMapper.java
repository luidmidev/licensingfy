package com.peluware.licensingfy.mappers;

import com.peluware.licensingfy.dto.LicenceSource;
import com.peluware.licensingfy.dto.request.LicenceRequest;
import com.peluware.licensingfy.dto.response.LicenceResponse;
import com.peluware.licensingfy.schemas.entities.Licence;
import com.peluware.licensingfy.utils.ApiKeyGenerator;
import com.peluware.licensingfy.utils.ReactiveMapper;
import com.peluware.licensingfy.verifiers.LicenceVerifiersManager;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.Instant;
import java.util.Optional;

@ApplicationScoped
public class LicenceMapper implements ReactiveMapper<Licence, LicenceRequest, LicenceResponse> {

    private final LicenceVerifiersManager licenceVerifiersManager;
    private final ApplicationMapper applicationMapper;
    private final ApiKeyGenerator apiKeyGenerator;

    public LicenceMapper(LicenceVerifiersManager licenceVerifiersManager, ApplicationMapper applicationMapper, ApiKeyGenerator apiKeyGenerator) {
        this.licenceVerifiersManager = licenceVerifiersManager;
        this.applicationMapper = applicationMapper;
        this.apiKeyGenerator = apiKeyGenerator;
    }

    @Override
    public Uni<Void> mapInput(LicenceRequest request, Licence entity, boolean isNew) {
        return Uni.createFrom().item(() -> {

            if (entity.getKey() == null) {
                entity.setKey(apiKeyGenerator.generateApiKey());
            }

            entity.setName(request.getName());
            entity.setActive(request.isActive());
            entity.setNotes(request.getNotes());
            entity.setIssuedTo(request.getIssuedTo());
            entity.setExpirationDate(request.getExpirationDate());

            var rateVerficationRequest = request.getRateVerification();
            if (rateVerficationRequest != null) {
                var rateVerification = Optional.ofNullable(entity.getRateVerification()).orElseGet(Licence.RateVerification::new);
                rateVerification.setMax(rateVerification.getMax());
                rateVerification.setTimeUnit(rateVerification.getTimeUnit());
                entity.setRateVerification(rateVerification);
            }

            var verifications = request.getVerifications();
            if (verifications.isEmpty()) {
                entity.setVerifications(null);
            } else {
                licenceVerifiersManager.checkVerificationsSchema(verifications);
                entity.setVerifications(verifications);
            }

            if (isNew) {
                entity.setGenerationDate(Instant.now());
            }
            return null;
        });
    }

    @Override
    public Uni<LicenceResponse> mapOutput(Licence entity) {
        return Uni.createFrom().item(() -> {

            var response = new LicenceResponse();
            response.setId(entity.getId());
            response.setSource(LicenceSource.of(entity));
            response.setKey(entity.getKey());
            response.setName(entity.getName());
            response.setActive(entity.isActive());
            response.setNotes(entity.getNotes());
            response.setIssuedTo(entity.getIssuedTo());
            response.setGenerationDate(entity.getGenerationDate());
            response.setExpirationDate(entity.getExpirationDate());

            var rateVerifications = entity.getRateVerification();

            if (rateVerifications != null) {
                var rateVerificationResponse = new LicenceResponse.RateVerification();
                rateVerificationResponse.setMax(rateVerifications.getMax());
                rateVerificationResponse.setTimeUnit(rateVerifications.getTimeUnit());
                rateVerificationResponse.setCurrent(rateVerifications.getCurrent());
                response.setRateVerification(rateVerificationResponse);
            } else {
                response.setRateVerification(null);
            }

            response.setVerifications(entity.getVerifications());
            return response;
        }).onItem().call(response -> setApplicationInResponse(response, entity));

    }

    public Uni<?> setApplicationInResponse(LicenceResponse response, Licence entity) {
        var application = entity.getApplication();
        return applicationMapper.mapOutput(application)
                .onItem().invoke(response::setApplication);
    }

}
