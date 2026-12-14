package com.specforge.ai.repository;


import com.specforge.ai.orchestration.state.WorkflowState;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
@Repository
public class InMemoryWorkflowRepository implements WorkflowRepository{
    private final Map<String, WorkflowState> workflows = new ConcurrentHashMap<>();

    @Override
    public void save(WorkflowState state) {
        // Validate ID
        workflows.put(state.getWorkflowId(), state);
    }

    @Override
    public Optional<WorkflowState> findById(String workflowId) {
       
       return Optional.ofNullable(workflows.get(workflowId));
    }

    @Override
    public boolean existsById(String workflowId) {
        return workflows.containsKey(workflowId);
    }

    @Override
    public void deleteById(String workflowId) {
        workflows.remove(workflowId);
    }
}
