package com.specforge.ai.agents.diagram.dto;

import com.specforge.ai.agents.writer.dto.SrsSection;
import com.specforge.ai.enums.WorkflowStatus;
import com.specforge.diagram.dto.DiagramMetadata;

import java.time.Instant;
import java.util.List;

public record SrsDocument(
        String workflowId,
        String projectName,
        String version,
        WorkflowStatus reviewStatus,
        Instant assembledAt,
        List<SrsSection> sections,
        List<DiagramMetadata> diagrams
) {
    public SrsDocument{
        sections = List.copyOf(sections);
    }
}