package com.specforge.ai.evidence.dto;

import com.specforge.ai.enums.EvidenceSourceType;
import com.specforge.ai.enums.EvidenceStatus;

public record EvidenceItem(
        String evidenceId,
        String workflowId,
        EvidenceSourceType sourceType,
        String content,
        String sourceReference,

        EvidenceStatus status
) {

}
