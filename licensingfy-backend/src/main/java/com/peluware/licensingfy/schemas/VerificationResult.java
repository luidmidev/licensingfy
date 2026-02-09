package com.peluware.licensingfy.schemas;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class VerificationResult {

    private boolean valid;

    private String code;

    public static VerificationResult valid() {
        return new VerificationResult(true, null);
    }

    public static VerificationResult invalid(String code) {
        return new VerificationResult(false, code);
    }
}
