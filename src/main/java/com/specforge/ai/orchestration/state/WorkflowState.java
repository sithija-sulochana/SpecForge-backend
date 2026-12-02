package com.specforge.ai.orchestration.state;

import com.specforge.ai.agents.analyst.dto.RawAnalystResult;
import com.specforge.ai.agents.extraction.dto.ExtractionResult;
import com.specforge.ai.agents.gap.dto.GapAnalysisResult;
import com.specforge.ai.enums.WorkflowStatus;
import com.specforge.ai.orchestration.dto.WorkFlowResult;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Component;


@Getter
@Setter
public class WorkflowState {
    private final String workflowId;

    private String projectName;

    private WorkflowStatus status;

    private ExtractionResult extractionResult;

    private RawAnalystResult analystResult;

    private GapAnalysisResult gapAnalysisResult;

    private String errorMessage;

    public WorkflowState(String workflowId) {
        this.workflowId = workflowId;
        this.status = WorkflowStatus.PENDING;
    }
    public WorkFlowResult toResult(){
        return new WorkFlowResult(
                workflowId,
                projectName,
                status,
                extractionResult,
                analystResult,
                gapAnalysisResult,
                errorMessage
        );
    }

}
