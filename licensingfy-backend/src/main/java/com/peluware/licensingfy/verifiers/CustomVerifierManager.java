package com.peluware.licensingfy.verifiers;

import io.quarkus.arc.All;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.BadRequestException;
import lombok.extern.slf4j.Slf4j;
import org.everit.json.schema.ValidationException;
import org.json.JSONObject;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@ApplicationScoped
public class CustomVerifierManager {

    /**
     * Mapa de verificadores por su ID, se lo creó por la necesidad de acceder rápidamente a un verificador específico
     * sin tener que recorrer la lista cada vez.
     */
    private final Map<String, CustomVerifier> verifierMap;

    public CustomVerifierManager(@All List<CustomVerifier> verifiers) {

        verifiers.forEach(verifier -> log.info("Registered Custom Verifier: {} - {}", verifier.getId(), verifier.getDescription()));

        //verificar que todos los ID sean únicos
        var duplicateIds = verifiers.stream()
                .collect(Collectors.groupingBy(CustomVerifier::getId, Collectors.counting()))
                .entrySet().stream()
                .filter(entry -> entry.getValue() > 1)
                .map(Map.Entry::getKey)
                .toList();

        if (!duplicateIds.isEmpty()) {
            throw new IllegalStateException("Duplicate Custom Verifier IDs found: " + duplicateIds);
        }

        this.verifierMap = verifiers.stream()
                .collect(Collectors.toMap(CustomVerifier::getId, Function.identity()));
    }


    public CustomVerifier getVerifier(String id) {
        return verifierMap.get(id);
    }


    public void checkCustomVerifications(JSONObject customVerifications) {
        var map = customVerifications.toMap();
        map.forEach((verifierId, value) -> {
            var verifier = getVerifier(verifierId);
            if (verifier == null) {
                throw new BadRequestException("El verificador personalizado [" + verifierId + "] no existe");
            }
            var schema = verifier.getSchema();
            try {
                schema.validate(value);
            } catch (ValidationException e) {
                throw new BadRequestException("Error en la validación del verificador personalizado [" + verifierId + "]: " + e.getMessage(), e);
            }
        });
    }
}