package com.specforge.ai.agents.diagram.dto;

import com.specforge.ai.agents.writer.dto.SrsSection;
import com.specforge.ai.enums.WorkflowStatus;

import java.time.Instant;
import java.util.List;

public record SrsDocument(
        String workflowId,
        String projectName,
        String version,
        WorkflowStatus reviewStatus,
        Instant assembledAt,
        List<SrsSection> sections
) {
    public SrsDocument{
        sections = List.copyOf(sections);
    }
}