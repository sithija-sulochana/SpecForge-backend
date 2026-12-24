package com.specforge.ai.agents.diagram.service;

import com.specforge.ai.agents.diagram.dto.ExportedDocument;
import com.specforge.ai.agents.diagram.dto.SrsDocument;
import com.specforge.ai.agents.diagram.exporter.impl.DocumentExporter;
import com.specforge.ai.agents.writer.dto.SrsSection;
import com.specforge.ai.enums.DocumentFormat;
import com.specforge.ai.enums.WorkflowStatus;
import com.specforge.ai.repository.WorkflowRepository;
import com.specforge.diagram.dto.DiagramArtifact;
import com.specforge.diagram.dto.DiagramMetadata;
import com.specforge.diagram.repository.DiagramRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class SrsDocumentService {
    private final WorkflowRepository workflowRepository;
    private final List<DocumentExporter> documentExporters;
    private final DiagramRepository diagramRepository;

    public SrsDocumentService(WorkflowRepository workflowRepository, List<DocumentExporter> documentExporters, DiagramRepository diagramRepository) {
        this.workflowRepository = workflowRepository;
        this.documentExporters = documentExporters;
        this.diagramRepository = diagramRepository;
    }
    public SrsDocument getSrsDocument(String workflowId){
        var state = workflowRepository.findById(workflowId).orElseThrow(
                ()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Workflow with ID " + workflowId + " not found")
        );
        var result = state.toResult();

        if(result.writerResult() == null){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "SRS document has not been generated yet");
        }
        if(result.status() != WorkflowStatus.SRS_REVIEWED && result.status() != WorkflowStatus.HUMAN_REVIEW_REQUIRED){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "SRS document is not in a state that allows retrieval. Current status: " + result.status());
        }
        var writerResult = state.getWriterResult();
        if(writerResult.sections() == null || writerResult.sections().isEmpty()){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "SRS document sections are empty or null");
        }
        List<SrsSection> sections = writerResult.sections().stream().sorted(Comparator.comparingInt(SrsSection::sectionNumber)).toList();
        List<DiagramMetadata> diagrams = diagramRepository.findByWorkflowId(workflowId).stream().map(this::toMetaData).toList();
        return new SrsDocument(workflowId,state.getProjectName(),writerResult.version(),result.status(), Instant.now(),sections,diagrams);


    }
    public ExportedDocument exportedDocument(String workflowId, DocumentFormat format){
        SrsDocument document = getSrsDocument(workflowId);
        DocumentExporter exporter = documentExporters.stream().filter(item -> item.suppoertFormat() == format).findFirst().orElseThrow(
                () -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "No exporter found for format: " + format)
        );
        byte[] content = exporter.exporter(document);
        String fileName = buildFileName(document, format);
        String contentType = format.getContentType();
        return new ExportedDocument(fileName, format.getContentType(), content);
    }
    private String buildFileName(SrsDocument srsDocument, DocumentFormat format){
        String projectName = srsDocument.projectName()
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9-]+", "-")
                .replaceAll("^-|-$", "");

        if (projectName.isBlank()) {
            projectName = "specforge";
        }

        return projectName + "-srs."
                + format.getExtension();
    }
    private DiagramMetadata toMetaData(DiagramArtifact artifact){
        String imageUrl = "/api/workflow/"+artifact.workflowId()+"/diagrams/"+artifact.diagramId()+"/image";
        return new DiagramMetadata(
                artifact.diagramId(),
                artifact.type(),
                artifact.title(),
                artifact.requirementIds(),
                imageUrl
        );
    }

}
