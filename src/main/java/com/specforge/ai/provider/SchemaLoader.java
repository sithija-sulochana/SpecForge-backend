package com.specforge.ai.provider;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;

@Component
public class SchemaLoader {
    private final ObjectMapper objectMapper;

    public SchemaLoader(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public JsonNode load(String fileName){
        try(InputStream stream = new ClassPathResource("schemas/"+fileName).getInputStream()){
            return objectMapper.readTree(stream);
        }catch (Exception e){
            throw new RuntimeException("Failed to load schema from file: " + fileName, e);
        }
    }
}
