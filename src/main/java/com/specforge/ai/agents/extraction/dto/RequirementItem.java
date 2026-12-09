
package com.specforge.ai.agents.extraction.dto;

import com.specforge.ai.enums.RequirementPriority;
import com.specforge.ai.enums.RequirementType;
import com.specforge.ai.evidence.dto.EvidenceReference;

import java.util.List;

public record RequirementItem(
        String id,
        String title,
        String description,
        RequirementType type,
        RequirementPriority priority,
        String sourceQuote,
        String source,
        Double confidence,
        List<EvidenceReference> evidenceReferences
) {}
