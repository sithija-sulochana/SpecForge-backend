package com.specforge.ai.service;

import com.specforge.ai.agents.extraction.dto.ExtractionInput;
import com.specforge.ai.orchestration.SrsWorkflowOrchestrator;
import com.specforge.ai.orchestration.dto.ClarificationRequest;
import com.specforge.ai.orchestration.dto.WorkFlowResult;
import com.specforge.ai.orchestration.state.WorkflowState;
import com.specforge.ai.repository.WorkflowRepository;
import org.springframework.stereotype.Service;

@Service
public class ClarificationService {
    private final SrsWorkflowOrchestrator srsWorkflowOrchestrator;
    private final WorkflowRepository workflowRepository;

    public ClarificationService(SrsWorkflowOrchestrator srsWorkflowOrchestrator, WorkflowRepository workflowRepository) {
        this.srsWorkflowOrchestrator = srsWorkflowOrchestrator;
        this.workflowRepository = workflowRepository;
    }

    public WorkFlowResult startWorkflow(ExtractionInput input){
        return srsWorkflowOrchestrator.execute(input);
    }
    public WorkFlowResult resumeAnswer(String workflowId, ClarificationRequest request){
        return srsWorkflowOrchestrator.resume(workflowId, request);
    }
    public WorkFlowResult getResult(String workflowId){
        WorkflowState state = workflowRepository.findById(workflowId)
                .orElseThrow(()-> new IllegalArgumentException("Workflow with ID " + workflowId + " not found."));

        synchronized (state) {
            return state.toResult();
        }
    }
}
