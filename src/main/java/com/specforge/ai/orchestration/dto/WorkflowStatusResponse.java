package com.specforge.ai.orchestration.dto;

import com.specforge.ai.enums.WorkflowStatus;

public record WorkflowStatusResponse(
        String workflowId,
        String projectName,
        WorkflowStatus status,
        Integer progress,
        String message,
        String errorMessage
) {
}
