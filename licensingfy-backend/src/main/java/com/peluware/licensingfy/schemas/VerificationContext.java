package com.peluware.licensingfy.schemas;

import lombok.Data;
import org.json.JSONObject;

import java.util.Map;

@Data
public class VerificationContext {
    private String licenceKey;
    private Map<String, Object> properties;

    public <T> T getProperty(String key, Class<T> type) {
        Object value = properties.get(key);
        if (type.isInstance(value)) {
            return type.cast(value);
        }
        throw new IllegalArgumentException("Property " + key + " is not of type " + type.getName() + ", actual type: " + (value != null ? value.getClass().getName() : "null"));
    }
}

