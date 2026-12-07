package com.specforge.ai.validation;

import com.specforge.ai.agents.gap.dto.GapAnalysisInput;
import com.specforge.ai.agents.gap.dto.GapAnalysisResult;
import com.specforge.ai.agents.gap.dto.RawGapAnalysisResult;
import com.specforge.ai.agents.gap.dto.RequirementGap;
import com.specforge.ai.enums.GapType;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class GapAnalysisValidator {
    public void validateInput(GapAnalysisInput input) {

        if (input == null) {
            throw new IllegalArgumentException("GapAnalysisInput cannot be null");
        }

        if (input.extractionResult() == null) {
            throw new IllegalArgumentException("ExtractionResult cannot be null");
        }

        if (input.analystResult() == null) {
            throw new IllegalArgumentException("AnalystResult cannot be null");
        }

        if (input.extractionResult().requirements() == null) {
            throw new IllegalArgumentException("Requirements cannot be null");
        }

        boolean hasError = input.extractionResult()
                .requirements()
                .stream()
                .anyMatch(req -> req == null
                        || req.id() == null
                        || req.id().isBlank());

        if (hasError) {
            throw new IllegalArgumentException("Requirements contain invalid IDs");
        }
    }

    public void validateOutput(GapAnalysisResult result, GapAnalysisInput input){
        if(result == null){
            throw new IllegalArgumentException("GapAnalysisResult cannot be null");
        }
        if(result.projectName() == null || result.projectName().isBlank()){
            throw new IllegalArgumentException("GapAnalysisResult projectName cannot be null or blank");
        }

        if(result.gaps() == null){
            throw new IllegalArgumentException("GapAnalysisResult gaps cannot be null");
        }
        Set<String> validateIds = input.extractionResult().requirements()
                .stream().map(req-> req.id()).collect(Collectors.toSet());
        for (RequirementGap gap : result.gaps()){
            validateGap(gap, validateIds);
        }


    }

    public void validateRawOutput(RawGapAnalysisResult rawGapAnalysisResult){
        if(rawGapAnalysisResult == null){
            throw new IllegalArgumentException("RawGapAnalysisResult cannot be null");
        }
        if(rawGapAnalysisResult.gaps() == null){
            throw new IllegalArgumentException("RawGapAnalysisResult gaps cannot be null");
        }
        if(rawGapAnalysisResult.projectName() == null || rawGapAnalysisResult.projectName().isBlank()){
            throw new IllegalArgumentException("RawGapAnalysisResult projectName cannot be null or blank");
        }
        if(rawGapAnalysisResult.gaps().stream().anyMatch(gap -> gap == null)){
            throw new IllegalArgumentException("RawGapAnalysisResult gaps cannot contain null values");
        }
    }
    private void validateGap(RequirementGap gap, Set<String> validRequirementIds) {

        if (gap == null) {
            throw new IllegalArgumentException("Gap cannot be null");
        }

        if (gap.gapId() == null || gap.gapId().isBlank()) {
            throw new IllegalArgumentException("Gap ID cannot be blank");
        }

        if (gap.requirementIds() == null) {
            throw new IllegalArgumentException("Requirement IDs cannot be null");
        }

        for (String id : gap.requirementIds()) {
            if (id == null || !validRequirementIds.contains(id)) {
                throw new IllegalArgumentException("Unknown requirement ID: " + id);
            }
        }

        if (gap.type() == null) {
            throw new IllegalArgumentException("Gap type cannot be null");
        }

        if (gap.severity() == null) {
            throw new IllegalArgumentException("Gap severity cannot be null");
        }

        if (gap.description() == null || gap.description().isBlank()) {
            throw new IllegalArgumentException("Gap description cannot be blank");
        }

        if (gap.reason() == null || gap.reason().isBlank()) {
            throw new IllegalArgumentException("Gap reason cannot be blank");
        }

        if (gap.clarificationQuestion() == null || gap.clarificationQuestion().isBlank()) {
            throw new IllegalArgumentException("Clarification question cannot be blank");
        }

        if (!Double.isFinite(gap.confidence()) || gap.confidence() < 0.0 || gap.confidence() > 1.0) {
            throw new IllegalArgumentException("Confidence must be between 0 and 1");
        }
    }
}
