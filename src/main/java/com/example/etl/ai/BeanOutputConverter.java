package com.example.etl.ai;

import com.fasterxml.jackson.databind.ObjectMapper;

public class BeanOutputConverter<T> {
    private final Class<T> clazz;
    private final ObjectMapper objectMapper;

    public BeanOutputConverter(Class<T> clazz) {
        this.clazz = clazz;
        this.objectMapper = new ObjectMapper();
    }

    public String getFormatInstructions() {
        return "Your response should be in JSON format matching schema: " + clazz.getSimpleName();
    }

    public T convert(String text) {
        try {
            return objectMapper.readValue(text, clazz);
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert JSON response to " + clazz.getName() + ": " + e.getMessage(), e);
        }
    }
}
