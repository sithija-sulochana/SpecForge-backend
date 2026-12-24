package com.specforge.ai.service;

import com.specforge.ai.enums.WorkflowStatus;
import org.springframework.stereotype.Service;

@Service
public class WorkflowProgressService {
    public Integer calculateProgress(WorkflowStatus status){
        if(status == null){
            throw new IllegalArgumentException("WorkflowStatus cannot be null");
        }
        return switch (status){
            case QUEUED,PENDING -> 0;

            case RESUME_QUEUED, RESUMING  -> 0;

            case EXTRACTING ->10;

            case ANALYZING -> 25;

            case GAP_ANALYZING -> 40;

            case WAITING_FOR_CLARIFICATION -> 45;

            case READY_FOR_SRS, GENERATING_SRS -> 55;

            case SRS_DRAFT_READY -> 80;

            case REVIEWING_SRS -> 85;

            case REVISING_SRS -> 90;
            case GENERATING_DIAGRAMS -> 97;

            case SRS_REVIEWED, HUMAN_REVIEW_REQUIRED -> 100;


            case FAILED -> null;
        };
    }
    public String getStatusMessage(WorkflowStatus status){
        if (status == null) {
            throw new IllegalArgumentException(
                    "Workflow status cannot be null"
            );
        }
        return switch (status){
            case QUEUED,PENDING -> "Waiting for an available worker to start the workflow.";
            case RESUME_QUEUED  -> "Workflow is queued to resume after stakeholder clarification.";
            case RESUMING -> "Workflow is resuming.";
            case EXTRACTING ->"Extracting evidence-backed requirements";

            case ANALYZING ->"Analyzing requirements and business rules" ;

            case GAP_ANALYZING -> "Checking missing and ambiguous requirements";

            case WAITING_FOR_CLARIFICATION -> "Stakeholder clarification required";

            case READY_FOR_SRS,GENERATING_SRS -> "Generating SRS document Section ";

            case SRS_DRAFT_READY -> "Draft document generated";

            case REVIEWING_SRS ->"Reviewing accuracy and evidence grounding" ;

            case REVISING_SRS ->"Correcting identified issues";

            case GENERATING_DIAGRAMS -> "Generating system models and UML diagrams.";

            case SRS_REVIEWED -> "Automated workflow completed";
            case HUMAN_REVIEW_REQUIRED -> "Human review required to finalize the SRS document";
            case FAILED -> "Workflow failed. Please check the error message for details.";
        };

    }
}
