package com.specforge.ai.agents.writer.dto;

import com.specforge.ai.agents.analyst.dto.RawAnalystResult;
import com.specforge.ai.agents.extraction.dto.ExtractionResult;
import com.specforge.ai.agents.gap.dto.GapAnalysisResult;

public record SrsWriterInput(

        ExtractionResult extractionResult,
        RawAnalystResult analystResult,
        GapAnalysisResult gapAnalysisResult

) {}
