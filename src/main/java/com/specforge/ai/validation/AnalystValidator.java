package com.specforge.ai.validation;

import com.specforge.ai.agents.analyst.dto.RawAnalystResult;
import com.specforge.ai.agents.analyst.dto.RawAnalyzedRequirement;
import com.specforge.ai.agents.extraction.dto.ExtractionResult;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class AnalystValidator {
    public void validateOutput(
            RawAnalystResult result,
            ExtractionResult extractionResult
    ) {

        if (result == null) {
            throw new IllegalArgumentException("RawAnalystResult cannot be null.");
        }

        if (extractionResult == null) {
            throw new IllegalArgumentException("ExtractionResult cannot be null.");
        }

        if (result.analyses() == null) {
           throw new IllegalArgumentException("Analyses list cannot be null.");
        }

        if (result.overallObservations() == null) {
            throw new IllegalArgumentException("Overall observations list cannot be null.");
        }

        Set<String> originalIds = new HashSet<>();

        for (var requirement : extractionResult.requirements()) {
            originalIds.add(requirement.id());
        }

        Set<String> analyzedIds = new HashSet<>();

        for (RawAnalyzedRequirement analysis : result.analyses()) {

            if (analysis == null) {
                throw new IllegalArgumentException("RawAnalyzedRequirement cannot be null.");
            }

            // Requirement ID validation
            if (analysis.requirementId() == null
                    || analysis.requirementId().isBlank()) {
                throw new IllegalArgumentException("Requirement ID in analysis cannot be null or blank.");
            }

            // Check duplicate analysis
            if (!analyzedIds.add(analysis.requirementId())) {
                throw new IllegalArgumentException("Duplicate analysis found for requirement ID: " + analysis.requirementId());
            }

            // Check whether AI used a valid original ID
            if (!originalIds.contains(analysis.requirementId())) {
                throw new IllegalArgumentException("Analysis contains an invalid requirement ID: " + analysis.requirementId());
            }

            // Quality score validation
            Double score = analysis.qualityScore();

            if (score == null || !Double.isFinite(score)
                    || score < 0.0 || score > 1.0) {
                throw new IllegalArgumentException("Quality score must be a finite number between 0.0 and 1.0 for requirement ID: " + analysis.requirementId());
            }

            // Required list fields must not be null
            if (analysis.businessRules() == null
                    || analysis.userRoles() == null
                    || analysis.dependencies() == null
                    || analysis.constraints() == null
                    || analysis.acceptanceCriteria() == null
                    || analysis.issues() == null
                    || analysis.suggestions() == null) {
                throw new IllegalArgumentException("All list fields in RawAnalyzedRequirement must be non-null for requirement ID: " + analysis.requirementId());
            }

            // Acceptance criteria policy
            if (analysis.acceptanceCriteria().isEmpty()) {
                throw new IllegalArgumentException("Acceptance criteria list must not be empty for requirement ID: " + analysis.requirementId());
            }

            // Validate dependency references
            for (String dependency : analysis.dependencies()) {

                if (dependency == null || dependency.isBlank()) {
                    throw new IllegalArgumentException("Dependency references must be non-null and non-blank for requirement ID: " + analysis.requirementId());
                }

                if (!originalIds.contains(dependency)) {
                    throw new IllegalArgumentException("Dependency reference '" + dependency + "' does not correspond to any original requirement ID for requirement ID: " + analysis.requirementId());
                }

                if (dependency.equals(analysis.requirementId())) {
                    throw new IllegalArgumentException("Requirement cannot depend on itself for requirement ID: " + analysis.requirementId());
                }
            }
        }

        // Check for missing analyses
        if (!analyzedIds.equals(originalIds)) {
            Set<String> missingIds = new HashSet<>(originalIds);
            missingIds.removeAll(analyzedIds);

            throw new IllegalArgumentException("Missing analyses for requirement IDs: " + missingIds);
        }
    }
    public void validateInput(ExtractionResult extractionResult){
        if(extractionResult == null){
            throw new IllegalArgumentException("ExtractionResult cannot be null.");
        }
        if(extractionResult.requirements() == null || extractionResult.requirements().isEmpty()){
            throw new IllegalArgumentException("ExtractionResult must contain at least one requirement.");
        }
        for(var requirement: extractionResult.requirements()){
            if(requirement == null){
                throw new IllegalArgumentException("Requirement cannot be null.");
            }
            if(requirement.id() == null || requirement.id().isBlank()){
                throw new IllegalArgumentException("Requirement ID cannot be null or blank.");
            }
        }

    }

}
