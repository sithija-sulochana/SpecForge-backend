package com.specforge.ai.controller;

import com.specforge.ai.agents.extraction.dto.ExtractionInput;
import com.specforge.ai.orchestration.dto.ClarificationRequest;
import com.specforge.ai.orchestration.dto.WorkFlowResult;
import com.specforge.ai.orchestration.dto.WorkflowStatusResponse;
import com.specforge.ai.orchestration.dto.WorkflowSubmission;
import com.specforge.ai.orchestration.state.WorkflowState;
import com.specforge.ai.service.ClarificationService;
import com.specforge.ai.service.WorkflowExecutionService;
import com.specforge.ai.service.WorkflowService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/workflow")
public class WorkflowController {
    private final WorkflowService workflowService;
    private final ClarificationService clarificationService;
    private final WorkflowExecutionService workflowExecutionService;

    public WorkflowController(WorkflowService workflowService, ClarificationService clarificationService, WorkflowExecutionService workflowExecutionService) {
        this.workflowService = workflowService;
        this.clarificationService = clarificationService;
        this.workflowExecutionService = workflowExecutionService;
    }
    @PostMapping("/run")
    public ResponseEntity<WorkflowSubmission> runWorkflow(@Valid @RequestBody ExtractionInput input) {
        WorkflowSubmission submission = workflowExecutionService.submit(input);
        return ResponseEntity.accepted().body(submission);
    }

    @PostMapping("/{workflowId}/clarify")
    public ResponseEntity<WorkflowSubmission> clarify(@PathVariable String workflowId, @RequestBody ClarificationRequest request){
        WorkflowSubmission submission = workflowExecutionService.submitClarification(workflowId,request);
        return ResponseEntity.accepted().body(submission);
    }
    @GetMapping("/{workflowId}")
    public WorkFlowResult getWorkflowResult(@PathVariable String workflowId){
        return clarificationService.getResult(workflowId);
    }
    @GetMapping("/{workflowId}/status")
    public WorkflowStatusResponse getStatus(@PathVariable String workflowId){
        return workflowExecutionService.getStatus(workflowId);
    }


}
