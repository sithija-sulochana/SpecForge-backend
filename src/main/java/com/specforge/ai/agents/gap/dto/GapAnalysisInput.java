package com.specforge.ai.agents.gap.dto;

import com.specforge.ai.agents.analyst.dto.RawAnalystResult;
import com.specforge.ai.agents.extraction.dto.ExtractionResult;
import com.specforge.ai.evidence.dto.EvidenceItem;

import java.util.List;

public record GapAnalysisInput(
        ExtractionResult extractionResult,
        RawAnalystResult analystResult,
        List<EvidenceItem> evidenceItems

) {}