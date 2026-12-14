package com.specforge.ai.orchestration.state;

import com.specforge.ai.agents.analyst.dto.RawAnalystResult;
import com.specforge.ai.agents.extraction.dto.ExtractionResult;
import com.specforge.ai.agents.gap.dto.GapAnalysisResult;
import com.specforge.ai.agents.writer.dto.SrsWriterResult;
import com.specforge.ai.agents.critic.dto.SrsCriticResult;
import com.specforge.ai.enums.WorkflowStatus;
import com.specforge.ai.evidence.dto.EvidenceItem;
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

    private final List<EvidenceItem> evidenceItems = new ArrayList<>();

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

    public void addEvidence(EvidenceItem evidenceItem){
        if(!workflowId.equals(evidenceItem.workflowId())){
            throw new IllegalArgumentException("Evidence item workflowId does not match WorkflowState workflowId");
        }
        for (EvidenceItem item : evidenceItems){
            if(item.equals(evidenceItem.evidenceId())){
                throw new IllegalArgumentException("Evidence item with the same evidenceId already exists in the WorkflowState");
            }

        }
        evidenceItems.add(evidenceItem);

    }
    public List<EvidenceItem> getEvidenceItems() {
        return List.copyOf(evidenceItems);
    }
}