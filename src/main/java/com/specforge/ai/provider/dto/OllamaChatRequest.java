package com.specforge.ai.provider.dto;

import java.util.List;
import java.util.Map;

public record OllamaChatRequest(
        String model,
        boolean stream,
        List<OllamaMessage> messages,
        Object format,
        Map<String, Object> options
) {

    public OllamaChatRequest(String model, boolean stream, List<OllamaMessage> messages) {
        this(model, stream, messages, "json", Map.of("temperature", 0.0));
    }

}

