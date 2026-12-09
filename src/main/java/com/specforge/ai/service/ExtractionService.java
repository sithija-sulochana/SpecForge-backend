package com.specforge.ai.service;

import com.specforge.ai.agents.extraction.ExtractionAgent;
import com.specforge.ai.agents.extraction.dto.ExtractionInput;
import com.specforge.ai.agents.extraction.dto.ExtractionResult;
import com.specforge.ai.evidence.dto.EvidenceItem;
import com.specforge.ai.evidence.dto.ExtractionContext;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ExtractionService {
    private final ExtractionAgent extractionAgent;
    private final EvidenceService evidenceService;

    public ExtractionService(ExtractionAgent extractionAgent, EvidenceService evidenceService) {
        this.extractionAgent = extractionAgent;
        this.evidenceService = evidenceService;
    }

    public ExtractionResult extractRequirements(ExtractionInput input) {
        String workflowId = UUID.randomUUID().toString();
        EvidenceItem evidenceItem = evidenceService.registerOriginalDescription(workflowId,input.description());
        ExtractionContext context = new ExtractionContext(workflowId,input.description(), List.of(evidenceItem));
        return extractionAgent.extract(context);

    }
}
