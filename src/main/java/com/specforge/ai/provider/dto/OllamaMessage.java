package com.specforge.ai.provider.dto;

public record OllamaMessage(
        String role,
        String content
) {}