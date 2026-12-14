package com.specforge.ai.agents.critic.dto;

import com.specforge.ai.agents.analyst.dto.RawAnalystResult;
import com.specforge.ai.agents.extraction.dto.ExtractionResult;
import com.specforge.ai.agents.gap.dto.GapAnalysisResult;
import com.specforge.ai.agents.writer.dto.SrsWriterResult;
import com.specforge.ai.evidence.dto.EvidenceItem;

import java.util.List;

public record SrsCriticInput(

        ExtractionResult extractionResult,
        RawAnalystResult analystResult,
        GapAnalysisResult gapAnalysisResult,
        SrsWriterResult writerResult,
        List<EvidenceItem>evidenceItems

) {}
