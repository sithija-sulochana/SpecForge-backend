package com.specforge.diagram.dto;

import com.specforge.diagram.enums.DiagramType;

import java.util.List;

public record DiagramArtifact(

        String diagramId,

        String workflowId,

        DiagramType type,

        String title,

        String source,

        List<String> requirementIds,

        byte[] imageContent

) {}