package com.peluware.licensingfy.utils;


import jakarta.enterprise.context.ApplicationScoped;
import java.nio.ByteBuffer;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

@ApplicationScoped
public class ApiKeyGenerator {

    private static final SecureRandom secureRandom = new SecureRandom();
    private static final Base64.Encoder base64Encoder = Base64.getUrlEncoder().withoutPadding();

    /**
     * Genera una API Key robusta.
     * Formato: [UUIDv4]-[timestamp]-[random]
     */
    public String generateApiKey() {
        // UUID aleatorio
        var uuidPart = UUID.randomUUID().toString().replace("-", "");

        // Timestamp en milisegundos
        var timestamp = Instant.now().toEpochMilli();
        var timestampBytes = ByteBuffer.allocate(Long.BYTES).putLong(timestamp).array();
        var timestampPart = base64Encoder.encodeToString(timestampBytes);

        // Parte aleatoria
        var randomBytes = new byte[16]; // 128 bits de aleatoriedad
        secureRandom.nextBytes(randomBytes);
        var randomPart = base64Encoder.encodeToString(randomBytes);

        // Combinación final
        return uuidPart + "-" + timestampPart + "-" + randomPart;
    }
}
