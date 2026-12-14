package com.specforge.ai.service;

import com.specforge.ai.agents.extraction.dto.ExtractionInput;
import com.specforge.ai.enums.WorkflowStatus;
import com.specforge.ai.orchestration.SrsWorkflowOrchestrator;
import com.specforge.ai.orchestration.dto.ClarificationRequest;
import com.specforge.ai.orchestration.dto.WorkflowStatusResponse;
import com.specforge.ai.orchestration.dto.WorkflowSubmission;
import com.specforge.ai.orchestration.state.WorkflowState;
import com.specforge.ai.repository.WorkflowRepository;
import com.specforge.ai.validation.ClarificationValidator;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

@Service
public class WorkflowExecutionService {
    private final SrsWorkflowOrchestrator orchestrator;
    private final WorkflowRepository workflowRepository;
    private final ThreadPoolTaskExecutor workflowExecutor;
    private final WorkflowProgressService workflowProgressService;
    private final ClarificationValidator clarificationValidator;
    public WorkflowExecutionService(SrsWorkflowOrchestrator orchestrator, WorkflowRepository workflowRepository, @Qualifier("workflowExecutor")  ThreadPoolTaskExecutor workflowExecutor1, WorkflowProgressService workflowProgressService, ClarificationValidator clarificationValidator) {
        this.orchestrator = orchestrator;
        this.workflowRepository = workflowRepository;
        this.workflowExecutor = workflowExecutor1;

        this.workflowProgressService = workflowProgressService;
        this.clarificationValidator = clarificationValidator;
    }
    public WorkflowSubmission submit(ExtractionInput input){
        WorkflowState state = orchestrator.initializeWorkflow(input);
        try{
            workflowExecutor.execute(()->orchestrator.executeWorkflow(state));
        }catch (TaskRejectedException e){
            state.setErrorMessage("Workflow submission rejected due to system overload. Please try again later.");
            state.setStatus(WorkflowStatus.FAILED);
            workflowRepository.save(state);
            throw e;
        }
        return new WorkflowSubmission(state.getWorkflowId(),WorkflowStatus.QUEUED);
    }
    public WorkflowStatusResponse getStatus(String workflowId){
        WorkflowState state = workflowRepository.findById(workflowId).orElseThrow(()-> new EntityNotFoundException("Workflow with ID " + workflowId + " not found."));

        synchronized (state){
            WorkflowStatus currentStatus = state.getStatus();
            Integer progress = workflowProgressService.calculateProgress(currentStatus);
            String message = workflowProgressService.getStatusMessage(currentStatus);
            return new WorkflowStatusResponse(workflowId, state.getProjectName(),currentStatus,progress,message,state.getErrorMessage());

        }


    }
    public WorkflowSubmission submitClarification(String workflowId, ClarificationRequest request){
        WorkflowState state = workflowRepository.findById(workflowId).orElseThrow(()-> new EntityNotFoundException("Workflow with ID " + workflowId + " not found."));
        synchronized (state){
            if(state.getStatus() != WorkflowStatus.WAITING_FOR_CLARIFICATION){
                throw new IllegalArgumentException("Workflow is not waiting for clarification");
            }
            clarificationValidator.validate(state,request);
            state.setStatus(WorkflowStatus.RESUME_QUEUED);
            try{
                workflowExecutor.execute(()->orchestrator.resumeQueuedWorkflow(state,request));
            }catch (TaskRejectedException e){
                synchronized (state){
                    state.setStatus(WorkflowStatus.WAITING_FOR_CLARIFICATION);

                }
                throw e;
            }
        }
        return new WorkflowSubmission(state.getWorkflowId(),WorkflowStatus.RESUME_QUEUED);

    }

}
