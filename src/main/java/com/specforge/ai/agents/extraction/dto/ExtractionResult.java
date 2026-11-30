package com.specforge.ai.agents.extraction.dto;


import java.util.List;

public record ExtractionResult(
        String projectName,
        List<String> actors,
        List<RequirementItem> requirements,
        List<String> assumptions,
        List<String> openQuestions
) {
}
