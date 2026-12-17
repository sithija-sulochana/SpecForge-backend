package com.specforge.ai.validation;

import com.specforge.ai.enums.EvidenceSourceType;
import com.specforge.ai.enums.EvidenceStatus;
import com.specforge.ai.evidence.dto.EvidenceItem;
import com.specforge.ai.evidence.dto.EvidenceReference;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class EvidenceValidator {

    public void validateReferences(String workflowId, List<EvidenceReference> references, List<EvidenceItem> evidenceItems){
        if(references == null || references.isEmpty()){
            throw new IllegalArgumentException("Evidence references cannot be null or empty for workflow: " + workflowId);

        }
        Map<String, EvidenceItem> evidenceMap = evidenceItems.stream().collect(Collectors.toMap(EvidenceItem::evidenceId, Function.identity()));
        for(EvidenceReference reference : references){
            EvidenceItem evidenceItem = evidenceMap.get(reference.evidenceId());
            if(evidenceItem == null){
                throw new IllegalArgumentException("Evidence reference with ID " + reference.evidenceId() + " does not exist in the provided evidence items for workflow: " + workflowId);

            }
            if(!workflowId.equals(evidenceItem.workflowId())){
                throw new IllegalArgumentException("Evidence reference with ID " + reference.evidenceId() + " does not belong to the workflow: " + workflowId);
            }
            if(evidenceItem.status() != EvidenceStatus.CONFIRMED || evidenceItem.sourceType() == EvidenceSourceType.AI_INFERENCE){
                throw new IllegalArgumentException("Evidence reference with ID " + reference.evidenceId() + " is not confirmed or is an AI inference for workflow: " + workflowId);
            }
            String quote = reference.sourceQuote();
            if(quote == null || quote.isBlank()){
                throw new IllegalArgumentException("Evidence reference with ID " + reference.evidenceId() + " has an empty or null source quote for workflow: " + workflowId);
            }
            if(!evidenceItem.content().toLowerCase(Locale.ROOT).contains(quote.toLowerCase(Locale.ROOT))){
                System.out.println("Evidence ID: " + evidenceItem.evidenceId());

                System.out.println("Original evidence: ["
                        + evidenceItem.content() + "]");

                System.out.println("Generated quote: ["
                        + quote + "]");
                throw new IllegalArgumentException("Evidence reference with ID " + reference.evidenceId() + " has a source quote that does not match the evidence content for workflow: " + workflowId);
            }

        }

    }
}
