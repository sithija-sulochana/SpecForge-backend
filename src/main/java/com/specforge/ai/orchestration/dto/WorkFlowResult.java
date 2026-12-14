package com.specforge.ai.orchestration.dto;

import com.specforge.ai.agents.analyst.dto.RawAnalystResult;
import com.specforge.ai.agents.extraction.dto.ExtractionResult;
import com.specforge.ai.agents.gap.dto.GapAnalysisResult;
import com.specforge.ai.enums.WorkflowStatus;

public record WorkFlowResult(
        String workflowId,
        String projectName,
        WorkflowStatus status,
        ExtractionResult extractionResult,
        RawAnalystResult analystResult,
        GapAnalysisResult gapAnalysisResult,
        String errorMessage
) {
}
