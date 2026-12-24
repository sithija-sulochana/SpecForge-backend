package com.specforge.ai.orchestration;

import com.specforge.ai.agents.analyst.AnalystAgent;
import com.specforge.ai.agents.analyst.dto.AnalystInput;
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
import com.specforge.ai.evidence.dto.EvidenceItem;
import com.specforge.ai.evidence.dto.ExtractionContext;
import com.specforge.ai.orchestration.dto.ClarificationAnswer;
import com.specforge.ai.orchestration.dto.ClarificationRequest;
import com.specforge.ai.orchestration.dto.ResolvedClarification;
import com.specforge.ai.orchestration.dto.WorkFlowResult;
import com.specforge.ai.orchestration.state.WorkflowState;
import com.specforge.ai.repository.WorkflowRepository;
import com.specforge.ai.service.EvidenceService;
import com.specforge.ai.service.SrsRevisionService;
import com.specforge.ai.service.WorkflowMetricsService;
import com.specforge.ai.validation.ClarificationValidator;
import com.specforge.diagram.service.DiagramService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;


@Component

public class SrsWorkflowOrchestrator {
    private final ExtractionAgent extractionAgent;

    private final AnalystAgent analystAgent;

    private final GapAnalysisAgent gapAnalysisAgent;
    private final SrsRevisionService revisionService;
    private final SrsCriticAgent srsCriticAgent;
    private final SrsWriterAgent srsWriterAgent;

    private final WorkflowRepository workflowRepository;
    private final ClarificationValidator clarificationValidator;
    private final EvidenceService evidenceService;
    private static final int MAX_REVISIONS = 1;
    private static final Logger log = LoggerFactory.getLogger(SrsWorkflowOrchestrator.class);
    private final WorkflowMetricsService workflowMetricsService;
    private final DiagramService diagramService;
    public SrsWorkflowOrchestrator(ExtractionAgent extractionAgent, AnalystAgent analystAgent, GapAnalysisAgent gapAnalysisAgent, SrsRevisionService revisionService, SrsCriticAgent srsCriticAgent, SrsWriterAgent srsWriterAgent, WorkflowRepository workflowRepository, ClarificationValidator clarificationValidator, EvidenceService evidenceService, WorkflowMetricsService workflowMetricsService, DiagramService diagramService) {
        this.extractionAgent = extractionAgent;
        this.analystAgent = analystAgent;
        this.gapAnalysisAgent = gapAnalysisAgent;
        this.revisionService = revisionService;
        this.srsCriticAgent = srsCriticAgent;
        this.srsWriterAgent = srsWriterAgent;
        this.workflowRepository = workflowRepository;

        this.clarificationValidator = clarificationValidator;
        this.evidenceService = evidenceService;
        this.workflowMetricsService = workflowMetricsService;
        this.diagramService = diagramService;
    }

    public WorkFlowResult execute(ExtractionInput input) {
        WorkflowState workflowState = initializeWorkflow(input);
        return executeWorkflow(workflowState);
    }

    public WorkFlowResult resume(String workflowId, ClarificationRequest request){
        WorkflowState workflowState = workflowRepository.findById(workflowId).orElseThrow(()-> new IllegalArgumentException("Workflow with ID " + workflowId + " not found."));
        synchronized (workflowState){
            clarificationValidator.validate(workflowState, request);
            saveClarificationAnswers(workflowState, request);
            int currentRound = workflowState.getClarificationRound();

            for (ClarificationAnswer answer : request.answers()){
                EvidenceItem evidence = evidenceService.registerClarification(workflowState.getWorkflowId(),answer.gapId(),currentRound,answer.answer(),workflowState.getEvidenceItems());
                
                workflowState.addEvidence(evidence);
            }

            workflowState.setStatus(WorkflowStatus.RESUMING);
            workflowState.setErrorMessage(null);
            workflowState.setRevisionCount(0);


            workflowState.setExtractionResult(null);
            workflowState.setAnalystResult(null);
            workflowState.setGapAnalysisResult(null);
            workflowState.setWriterResult(null);
            workflowState.setCriticResult(null);


        }
        return runPipeline(workflowState);
    }
    private WorkFlowResult runPipeline(WorkflowState workflowState) {



        RawAnalystResult anaRes;
        GapAnalysisResult gapResult = null;



        try {
            List<EvidenceItem> comfirmedEvidence = evidenceService.getConfirmedEvidence(workflowState.getEvidenceItems());
            ExtractionContext contex = new ExtractionContext(workflowState.getWorkflowId(), workflowState.getOriginalDescription(),comfirmedEvidence);
            //Extraction
            workflowState.setStatus(WorkflowStatus.EXTRACTING);
            log.info("[{}] Starting extraction",
                    workflowState.getWorkflowId());

            ExtractionResult extractionRes = workflowMetricsService.measure(workflowState,"EXTRACTING",()-> extractionAgent.extract(contex));


            workflowState.updateExtractionResult(extractionRes);

            //Analyst
            workflowState.setStatus(WorkflowStatus.ANALYZING);
            AnalystInput analystInput = new AnalystInput(extractionRes,comfirmedEvidence);
            log.info("[{}] Starting analysis",
                    workflowState.getWorkflowId());
            anaRes = workflowMetricsService.measure(workflowState,"ANALYZING",()-> analystAgent.analyze(analystInput));
            workflowState.setAnalystResult(anaRes);

            //Gap Analysis
            workflowState.setStatus(WorkflowStatus.GAP_ANALYZING);
            log.info("[{}] Starting gap analysis",
                    workflowState.getWorkflowId());
            var gapInput = new GapAnalysisInput(extractionRes, anaRes,comfirmedEvidence);
            gapResult = workflowMetricsService.measure(workflowState,"GAP_ANALYZING",()-> gapAnalysisAgent.execute(gapInput));
            workflowState.setGapAnalysisResult(gapResult);

            //Human-In-the-Loop
            if (gapResult.requiresClarification()) {
                workflowState.setStatus(WorkflowStatus.WAITING_FOR_CLARIFICATION);
                workflowRepository.save(workflowState);
                return workflowState.toResult();
            }
            //SRS Generation
            workflowState.setStatus(WorkflowStatus.READY_FOR_SRS);
            SrsWriterInput writerInput = new SrsWriterInput(extractionRes, anaRes, gapResult, comfirmedEvidence);
            log.info("[{}] Starting SRS generation",
                    workflowState.getWorkflowId());
            workflowState.setStatus(WorkflowStatus.GENERATING_SRS);
            SrsWriterResult writerResult = workflowMetricsService.measure(workflowState,"GENERATING_SRS",()-> srsWriterAgent.execute(writerInput));
            log.info(
                    "Workflow evidence IDs: {}",
                    workflowState.getEvidenceItems()
                            .stream()
                            .map(EvidenceItem::evidenceId)
                            .toList()
            );
            workflowState.setWriterResult(writerResult);
            workflowState.setStatus(WorkflowStatus.SRS_DRAFT_READY);

            // Critic Review
            workflowState.setStatus(WorkflowStatus.REVIEWING_SRS);

            log.info("[{}] Reviewing SRS",
                    workflowState.getWorkflowId());

            SrsCriticInput criticInput = new SrsCriticInput(extractionRes, anaRes, gapResult, writerResult,comfirmedEvidence);

            SrsCriticResult criticResult = workflowMetricsService.measure(workflowState,"REVIEWING_SRS",()-> srsCriticAgent.execute(criticInput));

            workflowState.setCriticResult(criticResult);

            // TODO: Revision loop
            int revisionCount = 0;
            while(criticResult.requiresRevision() && revisionCount < MAX_REVISIONS){
                if(criticResult.issues().isEmpty()){
                    break;
                }
                workflowState.setStatus(WorkflowStatus.REVISING_SRS);
                log.info("[{}] Revising SRS, revision count: {}", workflowState.getWorkflowId(), revisionCount + 1);
                SrsWriterResult currentWriterResult = writerResult;
                SrsCriticResult currentCriticResult = criticResult;
                SrsWriterResult reviseDocument = workflowMetricsService.measure(workflowState,"REVISING_SRS",()-> revisionService.revise(writerInput, currentWriterResult, currentCriticResult));
                if(reviseDocument.sections().equals(writerResult.sections())){
                    break;
                }
                workflowState.setStatus(WorkflowStatus.REVIEWING_SRS);
                SrsCriticInput reviseCriticInput = new SrsCriticInput(
                        extractionRes,
                        anaRes,
                        gapResult,
                        reviseDocument,
                        comfirmedEvidence
                );
                SrsCriticResult revisedCriticResult = workflowMetricsService.measure(workflowState,"REVIEWING_SRS",()-> srsCriticAgent.execute(reviseCriticInput));

                writerResult = reviseDocument;
                criticResult = revisedCriticResult;

                workflowState.setWriterResult(writerResult);
                workflowState.setCriticResult(criticResult);

                revisionCount++;
                workflowState.setRevisionCount(revisionCount);
            }

            generateDiagram(workflowState);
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

        workflowRepository.save(workflowState);
        return workflowState.toResult();
    }

    private String buildEnrichedContext(WorkflowState state) {
        StringBuilder context = new StringBuilder();
        context.append("ORIGINAL PROJECT DESCRIPTION:\n").append(state.getOriginalDescription()).append("\n\n");
        context.append("STAKEHOLDER CLARIFICATIONS:\n");
        for (ResolvedClarification clarification : state.getClarificationHistory()){
            context.append("Question : ").append(clarification.question()).append("\n");
            context.append("Answer : ").append(clarification.answer()).append("\n\n");
        }
        return context.toString();
    }

    private void saveClarificationAnswers(WorkflowState state, ClarificationRequest request) {
        int round = state.getClarificationRound()+1;
        List<ResolvedClarification> newAnswers = new ArrayList<>();

        for (ClarificationAnswer answer :request.answers()){
            var matchingGap = state.getGapAnalysisResult().gaps()
                    .stream().filter(gap -> gap.gapId().equals(answer.gapId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("No matching gap found for gapId " + answer.gapId()));

            ResolvedClarification clarification = new ResolvedClarification(round, answer.gapId(), matchingGap.clarificationQuestion(), answer.answer());
            newAnswers.add(clarification);
        }
        state.addClarificationHistory(newAnswers,round);
    }
    public WorkflowState initializeWorkflow(ExtractionInput input){
        if(input.description() == null || input.description().isBlank()){
            throw new IllegalArgumentException("Project description cannot be null or blank");
        }
        WorkflowState state = new WorkflowState(UUID.randomUUID().toString());
        state.setOriginalDescription(input.description());
        EvidenceItem item = evidenceService.registerOriginalDescription(state.getWorkflowId(),input.description());
        state.addEvidence(item);
        state.setStatus(WorkflowStatus.QUEUED);
        workflowRepository.save(state);
        return state;
    }
    public WorkFlowResult executeWorkflow(WorkflowState workflowState){
        return runPipeline(workflowState);
    }

    public WorkFlowResult resumeQueuedWorkflow(WorkflowState state, ClarificationRequest request) {
        try{
            synchronized (state){
                if(state.getStatus() != WorkflowStatus.RESUME_QUEUED){
                    throw new IllegalArgumentException("Workflow is not in a state that can be resumed. Current status: " + state.getStatus());
                }
                state.setStatus(WorkflowStatus.RESUMING);
                saveClarificationAnswers(state,request);
                int countRound = state.getClarificationRound();
                for (ClarificationAnswer answer : request.answers()){
                    EvidenceItem evidence = evidenceService.registerClarification(state.getWorkflowId(), answer.gapId(),countRound, answer.answer(),state.getEvidenceItems());
                    state.addEvidence(evidence);
                }
                state.resetAgentResults();

            }
            return runPipeline(state);
        }catch (Exception e){
            log.error("[{}] Failed to resume workflow",state.getWorkflowId(),e);
            state.markFailed("Workflow resumption failed");
            workflowRepository.save(state);
            return state.toResult();
        }
    }

    public void generateDiagram(WorkflowState state){
        var result = state.toResult();
        diagramService.generateUseCaseDiagram(state.getWorkflowId(),result.extractionResult(),result.analystResult());
    }

}
