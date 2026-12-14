package com.specforge.ai.orchestration.dto;

import com.specforge.ai.enums.WorkflowStatus;

public record WorkflowSubmission(
        String workflowId,
        WorkflowStatus status
) {
}
