package com.specforge.ai.evidence.dto;

import java.util.List;

public record ExtractionContext(
        String workflowId,
        String description,
        List<EvidenceItem> evidenceItems
) {
}
