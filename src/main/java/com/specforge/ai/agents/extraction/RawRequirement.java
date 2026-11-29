package com.specforge.ai.agents.extraction;

import com.specforge.ai.agents.extraction.enums.RequirementPriority;
import com.specforge.ai.agents.extraction.enums.RequirementType;

public record RawRequirement(
        String title,
        String description,
        RequirementType type,
        RequirementPriority priority,
        String sourceQuote,
        Double confidence
) {
}