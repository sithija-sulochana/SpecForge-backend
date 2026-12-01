package com.specforge.ai.agents.gap.dto;

import com.specforge.ai.agents.analyst.dto.RawAnalystResult;
import com.specforge.ai.agents.extraction.dto.ExtractionResult;

public record GapAnalysisInput(
        ExtractionResult extractionResult,
        RawAnalystResult analystResult
) {}