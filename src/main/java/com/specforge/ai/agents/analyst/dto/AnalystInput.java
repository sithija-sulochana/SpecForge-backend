package com.specforge.ai.agents.analyst.dto;

import com.specforge.ai.agents.extraction.dto.ExtractionResult;
import com.specforge.ai.evidence.dto.EvidenceItem;

import java.util.List;

public record AnalystInput(
        ExtractionResult extractionResult,
        List<EvidenceItem> evidenceItems
) {
}
