package com.specforge.ai.agents.extraction.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ExtractionInput(
        @NotBlank(message = "Input text cannot be empty")
        @Size(max = 10000, message = "Project description must not exceed 10000 characters")
        String description
//        @NotBlank(message = "Context cannot be empty")
//        String context
) {
}