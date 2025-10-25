package com.peluware.licensingfy.dto.request;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.json.JSONObject;

import java.util.Map;

@Data
public class LicenceVerificationRequest {

    @NotNull
    @NotBlank
    private String licenceKey;

    @NotBlank
    private String scope;

    @JsonIgnore
    private JSONObject properties = new JSONObject();

    @JsonAnySetter
    public void setProperty(String name, Object value) {
        this.properties.put(name, value);
    }

    @JsonAnyGetter
    public Map<String, Object> getPropertiesMap() {
        return this.properties.toMap();
    }
}
