package com.specforge.ai.agents.diagram.exporter;

import com.specforge.ai.agents.diagram.dto.SrsDocument;
import com.specforge.ai.agents.diagram.exporter.impl.DocumentExporter;
import com.specforge.ai.enums.DocumentFormat;
import org.springframework.stereotype.Component;

@Component
public class MarkdownExporter implements DocumentExporter {

    @Override
    public DocumentFormat suppoertFormat() {
        return DocumentFormat.MARKDOWN;
    }

    @Override
    public byte[] exporter(SrsDocument document) {
        return new byte[0];
    }
}
