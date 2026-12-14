package com.specforge.document.dto;

public record ProcessedDocument(
        String fileName,
        String contentType,
        String extractedText,
        int characterCount
) {
}
