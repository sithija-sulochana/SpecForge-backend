package com.specforge.diagram.dto;

import com.specforge.diagram.enums.DiagramType;

import java.util.List;

public record DiagramMetadata(

        String diagramId,

        DiagramType type,

        String title,

        List<String> requirementIds,

        String imageUrl

) {}
