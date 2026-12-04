package com.specforge.ai.orchestration.dto;

import com.specforge.ai.agents.analyst.dto.RawAnalystResult;
import com.specforge.ai.agents.extraction.dto.ExtractionResult;
import com.specforge.ai.agents.gap.dto.GapAnalysisResult;
import com.specforge.ai.agents.writer.dto.SrsWriterResult;
import com.specforge.ai.agents.critic.dto.SrsCriticResult;
import com.specforge.ai.enums.WorkflowStatus;

public record WorkFlowResult(

        String workflowId,

        String projectName,

        WorkflowStatus status,

        ExtractionResult extractionResult,

        RawAnalystResult analystResult,

        GapAnalysisResult gapAnalysisResult,

        SrsWriterResult writerResult,

        SrsCriticResult criticResult,

        int revisionCount,

        String errorMessage

) {}