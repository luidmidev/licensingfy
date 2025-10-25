package com.peluware.licensingfy.models;

import lombok.Data;
import org.json.JSONObject;

@Data
public class VerificationContext {
    private String licenceKey;
    private JSONObject properties;
}

