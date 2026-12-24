package com.specforge.diagram.controller;

import com.specforge.diagram.dto.DiagramArtifact;
import com.specforge.diagram.service.DiagramService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/workflow/{workflowId}/diagrams")
public class DiagramController {
    private final DiagramService diagramService;

    public DiagramController(DiagramService diagramService) {
        this.diagramService = diagramService;
    }
    @GetMapping("/{diagramId}/image")
    public ResponseEntity<byte[]> getDiagramImage(@PathVariable String workflowId, @PathVariable String diagramId){
        DiagramArtifact artifact = diagramService.getDiagram(workflowId, diagramId);
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .body(artifact.imageContent());
    }
}
