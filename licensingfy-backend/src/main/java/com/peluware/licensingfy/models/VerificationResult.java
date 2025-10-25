package com.peluware.licensingfy.models;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class VerificationResult {
    private boolean valid;
    private String message;

    public static VerificationResult valid(String message) {
        return new VerificationResult(true, message);
    }

    public static VerificationResult valid() {
        return valid(null);
    }

    public static VerificationResult invalid(String message) {
        return new VerificationResult(false, message);
    }
}
