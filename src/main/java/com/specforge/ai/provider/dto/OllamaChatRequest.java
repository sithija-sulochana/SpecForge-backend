package com.specforge.ai.provider.dto;

import java.util.List;
import java.util.Map;

public record OllamaChatRequest(
        String model,
        boolean stream,
        List<OllamaMessage> messages,
        Object format,
        Map<String, Object> options,
        boolean think
) {



}

