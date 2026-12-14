package com.specforge.ai.repository;

import com.specforge.ai.orchestration.state.WorkflowState;

import java.util.Optional;

public interface WorkflowRepository {
    void save(WorkflowState state);
    Optional<WorkflowState> findById(String workflowId);
    boolean existsById(String workflowId);
    void deleteById(String workflowId);
}
