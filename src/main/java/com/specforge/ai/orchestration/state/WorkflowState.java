package com.specforge.ai.orchestration.state;

import com.specforge.ai.agents.analyst.dto.RawAnalystResult;
import com.specforge.ai.agents.extraction.dto.ExtractionResult;
import com.specforge.ai.agents.gap.dto.GapAnalysisResult;
import com.specforge.ai.agents.writer.dto.SrsWriterResult;
import com.specforge.ai.agents.critic.dto.SrsCriticResult;
import com.specforge.ai.enums.WorkflowStatus;
import com.specforge.ai.orchestration.dto.ClarificationAnswer;
import com.specforge.ai.orchestration.dto.ResolvedClarification;
import com.specforge.ai.orchestration.dto.WorkFlowResult;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class WorkflowState {

    private final String workflowId;

    private String projectName;

    private WorkflowStatus status;

    private ExtractionResult extractionResult;

    private RawAnalystResult analystResult;

    private GapAnalysisResult gapAnalysisResult;

    // New fields
    private SrsWriterResult writerResult;

    private SrsCriticResult criticResult;

    private int revisionCount;

    private String errorMessage;
    private String originalDescription;

    private List<ResolvedClarification> clarificationHistory =
            new ArrayList<>();


    private int clarificationRound;

    public WorkflowState(String workflowId) {
        this.workflowId = workflowId;
        this.status = WorkflowStatus.PENDING;
        this.revisionCount = 0;
    }

    public WorkFlowResult toResult() {

        return new WorkFlowResult(
                workflowId,
                projectName,
                status,
                extractionResult,
                analystResult,
                gapAnalysisResult,
                writerResult,
                criticResult,
                revisionCount,
                errorMessage
        );
    }
}