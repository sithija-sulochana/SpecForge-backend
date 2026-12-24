package com.specforge.diagram.service;

import com.specforge.ai.agents.analyst.dto.RawAnalystResult;
import com.specforge.ai.agents.extraction.dto.ExtractionResult;
import com.specforge.ai.repository.WorkflowRepository;
import com.specforge.diagram.builder.PlantUmlUseCaseBuilder;
import com.specforge.diagram.builder.UseCaseModelBuilder;
import com.specforge.diagram.dto.DiagramArtifact;
import com.specforge.diagram.dto.DiagramMetadata;
import com.specforge.diagram.dto.usecase.UseCaseDiagramModel;
import com.specforge.diagram.enums.DiagramType;
import com.specforge.diagram.render.PlantUmlRenderer;
import com.specforge.diagram.repository.DiagramRepository;
import com.specforge.diagram.validator.UseCaseDiagramValidator;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
@Service
public class DiagramService {
    private final WorkflowRepository workflowRepository;

    private final UseCaseModelBuilder modelBuilder;

    private final UseCaseDiagramValidator validator;

    private final PlantUmlUseCaseBuilder sourceBuilder;

    private final PlantUmlRenderer renderer;

    private final DiagramRepository diagramRepository;

    public DiagramService(WorkflowRepository workflowRepository, UseCaseModelBuilder modelBuilder, UseCaseDiagramValidator validator, PlantUmlUseCaseBuilder sourceBuilder, PlantUmlRenderer renderer, DiagramRepository diagramRepository) {
        this.workflowRepository = workflowRepository;
        this.modelBuilder = modelBuilder;
        this.validator = validator;
        this.sourceBuilder = sourceBuilder;
        this.renderer = renderer;
        this.diagramRepository = diagramRepository;
    }

    public DiagramArtifact generateUseCaseDiagram(String workflowId, ExtractionResult extraction, RawAnalystResult analystResult){
        UseCaseDiagramModel model = modelBuilder.build(extraction, analystResult);
        validator.validate(model, extraction);
        String source = sourceBuilder.build(model);
        byte[] image = renderer.renderPng(source);
        List<String> requirementIds = model.useCases().stream()
                .flatMap(useCase -> useCase.requirementIds().stream())
                .toList();
        DiagramArtifact artifact = new DiagramArtifact(
                UUID.randomUUID().toString(),
                workflowId,
                DiagramType.USE_CASE,
                "System Use Case Diagram",
                source,
                requirementIds,
                image
        );
        diagramRepository.save(artifact);
        return artifact;
    }
    public DiagramArtifact getDiagram(String workflowId, String diagramId){
        return diagramRepository.findById(workflowId, diagramId)
                .orElseThrow(() -> new RuntimeException("Diagram not found"));
    }
}
