package com.specforge.ai.service;

import com.specforge.ai.enums.EvidenceSourceType;
import com.specforge.ai.enums.EvidenceStatus;
import com.specforge.ai.evidence.dto.EvidenceItem;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EvidenceService {
    public EvidenceItem registerOriginalDescription(String workflowId, String description) {
        if(workflowId == null || workflowId.isBlank()){
            throw new IllegalArgumentException("Workflow ID cannot be null or blank");
        }
        if(description == null || description.isBlank()){
            throw new IllegalArgumentException("Description cannot be null or blank");
        }
        return new EvidenceItem(
                "EVD-001",
                workflowId,
                EvidenceSourceType.ORIGINAL_DESCRIPTION,
                description,
                "original_description",
                EvidenceStatus.CONFIRMED
        );
    }
    public EvidenceItem registerClarification(String workflowId, String gapId, int round, String answer, List<EvidenceItem> existingEvidence){
        if(workflowId == null || workflowId.isBlank()){
            throw new IllegalArgumentException("Workflow ID cannot be null or blank");
        }
        if(gapId == null || gapId.isBlank()){
            throw new IllegalArgumentException("Gap ID cannot be null or blank");
        }
        if(answer == null || answer.isBlank()){
            throw new IllegalArgumentException("Answer cannot be null or blank");
        }
        if(existingEvidence == null || existingEvidence.isEmpty()){
            throw new IllegalArgumentException("Existing evidence cannot be null or empty");
        }
        if(round < 1){
            throw new IllegalArgumentException("Round number must be greater than or equal to 1");
        }
        for(EvidenceItem item : existingEvidence){
            if(!workflowId.equals(item.workflowId())){
                throw new IllegalArgumentException("All evidence items must belong to the same workflow");
            }
        }


        String evidenceId = generateEvidenceId(existingEvidence);
        String sourceReference = "round-" + round + ":" + gapId;
        return new EvidenceItem(
                evidenceId,
                workflowId,
                EvidenceSourceType.STAKEHOLDER_CLARIFICATION,
                answer,
                sourceReference,
                EvidenceStatus.CONFIRMED
        );



    }
    private String generateEvidenceId(
            List<EvidenceItem> existingEvidence
    ) {
        return String.format("EVD-%03d", existingEvidence.size() + 1);
    }

    public Optional<EvidenceItem> findEvidenceById(List<EvidenceItem> evidenceItems, String evidenceId) {
        return evidenceItems.stream()
                .filter(item ->
                        item.evidenceId().equals(evidenceId))
                .findFirst();
    }

    public List<EvidenceItem> getConfirmedEvidence(List<EvidenceItem> evidenceItems) {

        List<EvidenceItem> comfEvidence = evidenceItems.stream().filter(item ->item.status() == EvidenceStatus.CONFIRMED).filter(item -> item.sourceType() != EvidenceSourceType.AI_INFERENCE).toList();
        return comfEvidence;
    }
}
