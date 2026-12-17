package com.specforge.ai.enums;

public enum DocumentFormat {
    MARKDOWN("md", "text/markdown"),
    PDF("pdf", "application/pdf"),
    DOCX("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document");

    private final String extension;
    private final String ContentType;

    DocumentFormat(String extension, String contentType) {
        this.extension = extension;
        this.ContentType = contentType;
    }

    public String getContentType() {
        return ContentType;
    }

    public String getExtension() {
        return extension;
    }



}
