package com.specforge.ai.agents.extraction;

import com.specforge.ai.agents.extraction.dto.ExtractionResult;
import com.specforge.ai.agents.extraction.dto.RawExtractionResult;
import com.specforge.ai.agents.extraction.dto.RawRequirement;
import com.specforge.ai.agents.extraction.dto.RequirementItem;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class RequirementMapper {
    public ExtractionResult toFinalResult(RawExtractionResult rawResult) {
        List<RequirementItem> mappedItem = new ArrayList<>();
        List<RawRequirement> rawRequirements = rawResult.requirements();
        for (int i = 0; i < rawRequirements.size() ; i++) {
            RawRequirement raw = rawRequirements.get(i);
            if (raw == null) {
                throw new IllegalArgumentException("Requirement cannot be null");
            }
            String id = String.format("REQ-%03d", i + 1);
            RequirementItem item = new RequirementItem(
                    id,
                    raw.title(),
                    raw.description(),
                    raw.type(),
                    raw.priority(),
                    raw.sourceQuote(),
                    "user_input",
                    raw.confidence(),
                    List.copyOf(raw.evidenceReferences())
            );
            mappedItem.add(item);
        }
        return new ExtractionResult(
                rawResult.projectName(),
                rawResult.actors(),
                mappedItem,
                rawResult.assumptions(),
                rawResult.openQuestions()
        );
    }
//    private RequirementPriority normalizePriority(String priority){
//        if(priority == null){
//            return RequirementPriority.MEDIUM;
//        }
//        return switch (priority.trim().toUpperCase()) {
//            case "HIGH" -> RequirementPriority.HIGH;
//            case "LOW" -> RequirementPriority.LOW;
//            default -> RequirementPriority.MEDIUM;
//        };
//    }
}
