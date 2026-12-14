package com.specforge.ai.provider.dto;

public record OllamaChatResponse(
        OllamaMessage message,
        boolean done
) {}