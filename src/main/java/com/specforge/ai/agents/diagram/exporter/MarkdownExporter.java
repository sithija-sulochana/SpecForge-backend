package com.specforge.ai.agents.diagram.exporter;

import com.specforge.ai.agents.diagram.dto.SrsDocument;
import com.specforge.ai.agents.diagram.exporter.impl.DocumentExporter;
import com.specforge.ai.enums.DocumentFormat;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class MarkdownExporter implements DocumentExporter {

    @Override
    public DocumentFormat suppoertFormat() {
        return DocumentFormat.MARKDOWN;
    }

    @Override
    public byte[] exporter(SrsDocument document) {
        return buildMarkdown(document).getBytes(StandardCharsets.UTF_8);
    }
    public String buildMarkdown(SrsDocument document){
        StringBuilder content = new StringBuilder();
        content.append("# Software Requirements Specification\n\n");

        content.append("## ")
                .append(document.projectName())
                .append("\n\n");

        // 2. Metadata
        content.append("**Version:** ")
                .append(document.version())
                .append("\n\n");

        content.append("**Review Status:** ")
                .append(document.reviewStatus())
                .append("\n\n");

        content.append("**Assembled At:** ")
                .append(document.assembledAt())
                .append("\n\n");

        content.append("---\n\n");

        // 3. Table of contents
        content.append("## Table of Contents\n\n");

        for (var section : document.sections()) {
            content.append(section.sectionNumber())
                    .append(". ")
                    .append(section.title())
                    .append("\n");
        }

        content.append("\n---\n\n");

        // 4. Document sections
        for (var section : document.sections()) {

            content.append("## ")
                    .append(section.sectionNumber())
                    .append(". ")
                    .append(section.title())
                    .append("\n\n");

            content.append(section.content())
                    .append("\n\n");

            content.append("---\n\n");
        }

        return content.toString();
    }
    
}
