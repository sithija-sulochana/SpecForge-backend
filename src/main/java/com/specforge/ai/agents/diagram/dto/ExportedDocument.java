package com.specforge.ai.agents.diagram.dto;

public record ExportedDocument(
        String fileName,
        String contentType,
        byte[] content
) {
}
