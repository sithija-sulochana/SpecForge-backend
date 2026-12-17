package com.specforge.ai.agents.diagram.exporter.impl;

import com.specforge.ai.agents.diagram.dto.SrsDocument;
import com.specforge.ai.enums.DocumentFormat;

public interface DocumentExporter {
    DocumentFormat suppoertFormat();
    byte[] exporter(SrsDocument document);

}
