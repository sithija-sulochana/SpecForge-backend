package com.specforge.ai.controller;

import com.specforge.ai.agents.extraction.dto.ExtractionInput;
import com.specforge.ai.orchestration.dto.ClarificationRequest;
import com.specforge.ai.orchestration.dto.WorkFlowResult;
import com.specforge.ai.service.ClarificationService;
import com.specforge.ai.service.WorkflowService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/workflow")
public class WorkflowController {
    private final WorkflowService workflowService;
    private final ClarificationService clarificationService;

    public WorkflowController(WorkflowService workflowService, ClarificationService clarificationService) {
        this.workflowService = workflowService;
        this.clarificationService = clarificationService;
    }
    @PostMapping("/run")
    public WorkFlowResult runWorkflow(@Valid @RequestBody ExtractionInput input) {
        return workflowService.orchestrateWorkflow(input);
    }

    @PostMapping("/{workflowId}/clarify")
    public WorkFlowResult clarify(@PathVariable String workflowId, @RequestBody ClarificationRequest request){
        return clarificationService.resumeAnswer(workflowId, request);
    }
    @GetMapping("{workflowId}")
    public WorkFlowResult getWorkflowResult(@PathVariable String workflowId){
        return clarificationService.getResult(workflowId);
    }
}
