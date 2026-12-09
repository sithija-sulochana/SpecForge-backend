package com.specforge.ai.agents.writer.dto;

import com.specforge.ai.agents.analyst.dto.RawAnalystResult;
import com.specforge.ai.agents.extraction.dto.ExtractionResult;
import com.specforge.ai.agents.gap.dto.GapAnalysisResult;
import com.specforge.ai.evidence.dto.EvidenceItem;

import java.util.List;

public record SrsWriterInput(

        ExtractionResult extractionResult,
        RawAnalystResult analystResult,
        GapAnalysisResult gapAnalysisResult,
        List<EvidenceItem> evidenceItems

) {}
