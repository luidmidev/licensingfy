package com.peluware.licensingfy.mappers;

import com.peluware.licensingfy.dto.LicenceSource;
import com.peluware.licensingfy.dto.request.LicenceRequest;
import com.peluware.licensingfy.dto.response.LicenceResponse;
import com.peluware.licensingfy.models.entities.Licence;
import com.peluware.licensingfy.utils.ApiKeyGenerator;
import com.peluware.licensingfy.utils.EntityMapper;
import com.peluware.licensingfy.verifiers.CustomVerifierManager;
import jakarta.enterprise.context.ApplicationScoped;
import org.json.JSONObject;

import java.util.Optional;

@ApplicationScoped
public class LicenceMapper implements EntityMapper<LicenceRequest, LicenceResponse, Licence> {

    private final CustomVerifierManager customVerifierManager;
    private final ApplicationMapper applicationMapper;
    private final ApiKeyGenerator apiKeyGenerator;

    public LicenceMapper(CustomVerifierManager customVerifierManager, ApplicationMapper applicationMapper, ApiKeyGenerator apiKeyGenerator) {
        this.customVerifierManager = customVerifierManager;
        this.applicationMapper = applicationMapper;
        this.apiKeyGenerator = apiKeyGenerator;
    }

    public void toEntity(LicenceRequest request, Licence entity) {

        if (entity.getKey() == null) {
            entity.setKey(apiKeyGenerator.generateApiKey());
        }

        entity.setName(request.getName());
        entity.setActive(request.isActive());
        entity.setNotes(request.getNotes());
        entity.setIssuedTo(request.getIssuedTo());
        entity.setExpirationDate(request.getExpirationDate());
        entity.setScope(request.getScope());

        var rateVerficationRequest = request.getRateVerification();
        if (rateVerficationRequest != null) {
            var rateVerification = Optional.ofNullable(entity.getRateVerification()).orElseGet(Licence.RateVerification::new);
            rateVerification.setMax(rateVerification.getMax());
            rateVerification.setTimeUnit(rateVerification.getTimeUnit());
            entity.setRateVerification(rateVerification);
        }

        var verifications = new JSONObject(request.getCustomVerifications());
        if (!verifications.isEmpty()) {
            customVerifierManager.checkCustomVerifications(verifications);
            entity.setCustomVerifications(verifications);
        } else {
            entity.setCustomVerifications(null);
        }
    }

    public LicenceResponse toResponse(Licence entity) {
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
        response.setScope(entity.getScope());

        var application = entity.getApplication();
        response.setApplication(applicationMapper.toResponse(application));
        return response;
    }

}
