
package com.specforge.ai.agents.extraction.dto;

import com.specforge.ai.enums.RequirementPriority;
import com.specforge.ai.enums.RequirementType;

public record RequirementItem(
        String id,
        String title,
        String description,
        RequirementType type,
        RequirementPriority priority,
        String sourceQuote,
        String source,
        Double confidence
) {}
