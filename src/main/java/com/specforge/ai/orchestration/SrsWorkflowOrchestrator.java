package com.specforge.ai.orchestration;

import com.specforge.ai.agents.analyst.AnalystAgent;
import com.specforge.ai.agents.analyst.dto.RawAnalystResult;
import com.specforge.ai.agents.critic.SrsCriticAgent;
import com.specforge.ai.agents.critic.dto.SrsCriticInput;
import com.specforge.ai.agents.critic.dto.SrsCriticResult;
import com.specforge.ai.agents.extraction.ExtractionAgent;
import com.specforge.ai.agents.extraction.dto.ExtractionInput;
import com.specforge.ai.agents.extraction.dto.ExtractionResult;
import com.specforge.ai.agents.gap.GapAnalysisAgent;
import com.specforge.ai.agents.gap.dto.GapAnalysisInput;
import com.specforge.ai.agents.gap.dto.GapAnalysisResult;
import com.specforge.ai.agents.writer.SrsWriterAgent;
import com.specforge.ai.agents.writer.dto.SrsWriterInput;
import com.specforge.ai.agents.writer.dto.SrsWriterResult;
import com.specforge.ai.enums.WorkflowStatus;
import com.specforge.ai.orchestration.dto.WorkFlowResult;
import com.specforge.ai.orchestration.state.WorkflowState;
import com.specforge.ai.service.SrsRevisionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component

public class SrsWorkflowOrchestrator {
    private final ExtractionAgent extractionAgent;

    private final AnalystAgent analystAgent;

    private final GapAnalysisAgent gapAnalysisAgent;
    private final SrsRevisionService revisionService;
    private final SrsCriticAgent srsCriticAgent;
    private final SrsWriterAgent srsWriterAgent;
    private static final int MAX_REVISIONS = 1;
    private static final Logger log =
            LoggerFactory.getLogger(
                    SrsWorkflowOrchestrator.class
            );
    public SrsWorkflowOrchestrator(ExtractionAgent extractionAgent, AnalystAgent analystAgent, GapAnalysisAgent gapAnalysisAgent, SrsRevisionService revisionService, SrsCriticAgent srsCriticAgent, SrsWriterAgent srsWriterAgent) {
        this.extractionAgent = extractionAgent;
        this.analystAgent = analystAgent;
        this.gapAnalysisAgent = gapAnalysisAgent;
        this.revisionService = revisionService;
        this.srsCriticAgent = srsCriticAgent;
        this.srsWriterAgent = srsWriterAgent;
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

            if (gapResult.requiresClarification()) {
                workflowState.setStatus(WorkflowStatus.WAITING_FOR_CLARIFICATION);
                return workflowState.toResult();
            }

            workflowState.setStatus(WorkflowStatus.READY_FOR_SRS);
            log.info("[{}] Starting extraction",
                    workflowState.getWorkflowId());

            SrsWriterInput writerInput = new SrsWriterInput(extractionRes, anaRes, gapResult);
            workflowState.setStatus(WorkflowStatus.GENERATING_SRS);
            SrsWriterResult writerResult = srsWriterAgent.execute(writerInput);
            workflowState.setWriterResult(writerResult);
            workflowState.setStatus(WorkflowStatus.SRS_DRAFT_READY);

            workflowState.setStatus(WorkflowStatus.REVIEWING_SRS);

            log.info("[{}] Reviewing SRS",
                    workflowState.getWorkflowId());

            SrsCriticInput criticInput = new SrsCriticInput(
                    extractionRes,
                    anaRes,
                    gapResult,
                    writerResult
            );

            SrsCriticResult criticResult =
                    srsCriticAgent.execute(criticInput);

            workflowState.setCriticResult(criticResult);

            // TODO: Revision loop
            int revisionCount = 0;
            while(criticResult.requiresRevision() && revisionCount < MAX_REVISIONS){
                if(criticResult.issues().isEmpty()){
                    throw new IllegalArgumentException("Critic result indicates revision is required but no issues are provided.");
                }
                workflowState.setStatus(WorkflowStatus.REVISING_SRS);
                log.info("[{}] Revising SRS, revision count: {}", workflowState.getWorkflowId(), revisionCount + 1);
                SrsWriterResult reviseDocument = revisionService.revise(writerInput, writerResult, criticResult);
                if(reviseDocument.sections().equals(writerResult.sections())){
                    break;
                }
                workflowState.setStatus(WorkflowStatus.REVIEWING_SRS);
                SrsCriticInput reviseCriticInput = new SrsCriticInput(
                        extractionRes,
                        anaRes,
                        gapResult,
                        reviseDocument
                );
                SrsCriticResult revisedCriticResult = srsCriticAgent.execute(reviseCriticInput);

                writerResult = reviseDocument;
                criticResult = revisedCriticResult;

                workflowState.setWriterResult(writerResult);
                workflowState.setCriticResult(criticResult);

                revisionCount++;
                workflowState.setRevisionCount(revisionCount);
            }

            // Final decision
            if(criticResult.requiresRevision()){
                workflowState.setStatus(WorkflowStatus.HUMAN_REVIEW_REQUIRED);
            } else {
                workflowState.setStatus(WorkflowStatus.SRS_REVIEWED);
            }
            log.info("[{}] Workflow completed with status: {}",
                    workflowState.getWorkflowId(),
                    workflowState.getStatus());
            
        } catch (Exception e) {
            log.error("Workflow {} failed during {}", workflowState.getWorkflowId(), workflowState.getStatus(), e);
            workflowState.setStatus(WorkflowStatus.FAILED);
            workflowState.setErrorMessage("Workflow execution failed.");
        }

        return workflowState.toResult();
    }
}
