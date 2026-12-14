package com.specforge.ai.service;

import com.specforge.ai.agents.extraction.ExtractionAgent;
import com.specforge.ai.agents.extraction.dto.ExtractionInput;
import com.specforge.ai.agents.extraction.dto.ExtractionResult;
import org.springframework.stereotype.Service;

@Service
public class ExtractionService {
    private final ExtractionAgent extractionAgent;

    public ExtractionService(ExtractionAgent extractionAgent) {
        this.extractionAgent = extractionAgent;
    }

    public ExtractionResult extractRequirements(ExtractionInput input) {
        return extractionAgent.extract(input);
    }
}
