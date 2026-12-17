package com.specforge.ai.agents.diagram.dto;

import com.specforge.ai.enums.DiagramType;

import java.util.List;

public record Diagram(
        String diagramId,
        DiagramType diagramType,
        String title,
        String description,
        String mermaidCode,
        List<String> requirementId
) {
}
