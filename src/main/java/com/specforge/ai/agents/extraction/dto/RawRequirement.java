package com.specforge.ai.agents.extraction.dto;

import com.specforge.ai.enums.RequirementPriority;
import com.specforge.ai.enums.RequirementType;

public record RawRequirement(
        String title,
        String description,
        RequirementType type,
        RequirementPriority priority,
        String sourceQuote,
        Double confidence
) {
}