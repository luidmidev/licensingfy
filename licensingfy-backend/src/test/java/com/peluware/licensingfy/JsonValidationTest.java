package com.peluware.licensingfy;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsonorg.JsonOrgModule;
import org.everit.json.schema.loader.SchemaLoader;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public class JsonValidationTest {

    @Test
    public void testJsonValidationAndJackson() throws Exception {
        // 1️⃣ Crear JSONObject en memoria
        var persona = new JSONObject();
        persona.put("nombre", "Luis");
        persona.put("edad", 25);

        // 2️⃣ Definir esquema JSON
        var schemaStr = """
        {
          "type": "object",
          "properties": {
            "nombre": { "type": "string" },
            "edad": { "type": "integer", "minimum": 18 }
          },
          "required": ["nombre", "edad"]
        }
        """;

        var rawSchema = new JSONObject(schemaStr);
        var schema = SchemaLoader.load(rawSchema);

        // 3️⃣ Validar JSON con Everit
        assertDoesNotThrow(() -> schema.validate(persona));

        // 4️⃣ Serializar a String con Jackson
        var mapper = new ObjectMapper();
        mapper.registerModule(new JsonOrgModule());

        var jsonStr = mapper.writeValueAsString(persona);
        System.out.println("Serializado: " + jsonStr);

        // 5️⃣ Deserializar de vuelta a JSONObject
        var deserialized = mapper.readValue(jsonStr, JSONObject.class);

        // 6️⃣ Verificar que los datos se mantienen
        assertEquals("Luis", deserialized.getString("nombre"));
        assertEquals(25, deserialized.getInt("edad"));
    }
}
