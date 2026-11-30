package com.specforge.ai.agents.extraction.dto;


import java.util.List;

public record RawExtractionResult(
        String projectName,
        List<String> actors,
        List<RawRequirement> requirements,
        List<String> assumptions,
        List<String> openQuestions
) {
}