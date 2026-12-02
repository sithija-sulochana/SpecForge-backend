package com.specforge.ai.orchestration;

import com.specforge.ai.agents.analyst.AnalystAgent;
import com.specforge.ai.agents.analyst.dto.RawAnalystResult;
import com.specforge.ai.agents.extraction.ExtractionAgent;
import com.specforge.ai.agents.extraction.dto.ExtractionInput;
import com.specforge.ai.agents.extraction.dto.ExtractionResult;
import com.specforge.ai.agents.gap.GapAnalysisAgent;
import com.specforge.ai.agents.gap.dto.GapAnalysisInput;
import com.specforge.ai.agents.gap.dto.GapAnalysisResult;
import com.specforge.ai.enums.WorkflowStatus;
import com.specforge.ai.orchestration.dto.WorkFlowResult;
import com.specforge.ai.orchestration.state.WorkflowState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component

public class SrsWorkflowOrchestrator {
    private final ExtractionAgent extractionAgent;

    private final AnalystAgent analystAgent;

    private final GapAnalysisAgent gapAnalysisAgent;


    private static final Logger log =
            LoggerFactory.getLogger(
                    SrsWorkflowOrchestrator.class
            );
    public SrsWorkflowOrchestrator(ExtractionAgent extractionAgent, AnalystAgent analystAgent, GapAnalysisAgent gapAnalysisAgent) {
        this.extractionAgent = extractionAgent;
        this.analystAgent = analystAgent;
        this.gapAnalysisAgent = gapAnalysisAgent;
    }

    public WorkFlowResult execute(ExtractionInput input) {
        String projectName;
        ExtractionResult extractionRes;
        RawAnalystResult anaRes;
        GapAnalysisResult gapResult;
        WorkflowState workflowState = new WorkflowState(
                UUID.randomUUID().toString()
        );

        try {

            workflowState.setStatus(WorkflowStatus.EXTRACTING);
            log.info("[{}] Starting extraction",
                    workflowState.getWorkflowId());
            extractionRes = extractionAgent.extract(input);
            workflowState.setExtractionResult(extractionRes);
            workflowState.setProjectName(extractionRes.projectName());


            workflowState.setStatus(WorkflowStatus.ANALYZING);
            log.info("[{}] Starting analysis",
                    workflowState.getWorkflowId());
            anaRes = analystAgent.analyze(extractionRes);
            workflowState.setAnalystResult(anaRes);

            workflowState.setStatus(WorkflowStatus.GAP_ANALYZING);
            log.info("[{}] Starting gap analysis",
                    workflowState.getWorkflowId());
            var gapInput = new GapAnalysisInput(extractionRes, anaRes);
            gapResult = gapAnalysisAgent.execute(gapInput);
            workflowState.setGapAnalysisResult(gapResult);

            if(gapResult.requiresClarification()){
                workflowState.setStatus(WorkflowStatus.WAITING_FOR_CLARIFICATION);
            } else {
                workflowState.setStatus(WorkflowStatus.READY_FOR_SRS);
            }
            log.info("[{}] Starting extraction",
                    workflowState.getWorkflowId());

        } catch (Exception e) {
            log.error("Workflow {} failed during {}", workflowState.getWorkflowId(), workflowState.getStatus(), e);
            workflowState.setStatus(WorkflowStatus.FAILED);
            workflowState.setErrorMessage("Workflow execution failed.");
        }

        return workflowState.toResult();
    }
}
