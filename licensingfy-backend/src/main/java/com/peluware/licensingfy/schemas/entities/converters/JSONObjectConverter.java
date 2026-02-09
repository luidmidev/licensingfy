package com.peluware.licensingfy.schemas.entities.converters;

import jakarta.persistence.AttributeConverter;
import org.json.JSONObject;

public class JSONObjectConverter implements AttributeConverter<JSONObject, String> {

    @Override
    public String convertToDatabaseColumn(JSONObject attribute) {
        return attribute != null ? attribute.toString() : null;
    }

    @Override
    public JSONObject convertToEntityAttribute(String dbData) {
        return dbData != null ? new JSONObject(dbData) : null;
    }
}
