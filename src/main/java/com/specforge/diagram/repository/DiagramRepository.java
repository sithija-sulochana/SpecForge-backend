package com.specforge.diagram.repository;

import com.specforge.diagram.dto.DiagramArtifact;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
@Repository
public class DiagramRepository {
    private final Map<String, DiagramArtifact> diagrams = new ConcurrentHashMap<>();
    public void save(DiagramArtifact artifact){
        diagrams.put(artifact.diagramId(), artifact);
    }
    public Optional<DiagramArtifact> findById(String workflowId,String diagramId){
        return Optional.ofNullable(diagrams.get(diagramId));
    }
    public List<DiagramArtifact> findByWorkflowId(
            String workflowId
    ) {

        // TODO: Filter diagrams belonging to this workflow.
        List<DiagramArtifact> filteredDiagrams = diagrams.values().stream()
                .filter(diagram -> diagram.workflowId().equals(workflowId))
                .toList();

        return filteredDiagrams;
    }
}
