package com.specforge.ai.service;

import com.specforge.ai.agents.extraction.dto.ExtractionInput;
import com.specforge.ai.orchestration.SrsWorkflowOrchestrator;
import com.specforge.ai.orchestration.dto.WorkFlowResult;
import org.springframework.stereotype.Service;

@Service
public class WorkflowService {
    private final SrsWorkflowOrchestrator srsWorkflowOrchestrator;

    public WorkflowService(SrsWorkflowOrchestrator srsWorkflowOrchestrator) {
        this.srsWorkflowOrchestrator = srsWorkflowOrchestrator;
    }
    public WorkFlowResult orchestrateWorkflow(ExtractionInput input) {
        return srsWorkflowOrchestrator.execute(input);
    }
}
