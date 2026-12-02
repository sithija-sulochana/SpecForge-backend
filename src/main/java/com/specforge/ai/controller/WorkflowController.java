package com.specforge.ai.controller;

import com.specforge.ai.agents.extraction.dto.ExtractionInput;
import com.specforge.ai.orchestration.dto.WorkFlowResult;
import com.specforge.ai.service.WorkflowService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/workflow")
public class WorkflowController {
    private final WorkflowService workflowService;

    public WorkflowController(WorkflowService workflowService) {
        this.workflowService = workflowService;
    }
    @PostMapping("/run")
    public WorkFlowResult runWorkflow(@Valid @RequestBody ExtractionInput input) {
        return workflowService.orchestrateWorkflow(input);
    }
}
