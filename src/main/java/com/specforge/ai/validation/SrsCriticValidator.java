package com.specforge.ai.validation;

import com.specforge.ai.agents.critic.dto.RawCriticIssue;
import com.specforge.ai.agents.critic.dto.RawCriticResult;
import com.specforge.ai.agents.critic.dto.SrsCriticInput;
import org.springframework.stereotype.Component;

@Component
public class SrsCriticValidator {
    public void validateInput(SrsCriticInput input) {
        if(input == null){
            throw new IllegalArgumentException("SRS Critic input cannot be null");
        }
        if(input.extractionResult() == null){
            throw new IllegalArgumentException("ExtractionResult cannot be null");
        }
        if(input.writerResult() == null){
            throw new IllegalArgumentException("SRS Writer result cannot be null");
        }
        if(input.gapAnalysisResult() == null){
            throw new IllegalArgumentException("GapAnalysisResult cannot be null");
        }
        if(input.analystResult() == null){
            throw new IllegalArgumentException("AnalystResult cannot be null");
        }
       String projectName = input.extractionResult().projectName();

        if(!(projectName.equals(input.writerResult().projectName()))){
            throw new IllegalArgumentException("Project name in ExtractionResult and SRS Writer result must match");
        }
        if(input.extractionResult().requirements() == null || input.extractionResult().requirements().isEmpty()){
            throw new IllegalArgumentException("Requirements in ExtractionResult cannot be null");
        }
        if(input.writerResult().sections() == null || input.writerResult().sections().isEmpty()){
            throw new IllegalArgumentException("Sections in SRS Writer result cannot be null or empty");
        }


    }

    public void validateResult(RawCriticResult result, SrsCriticInput input) {
        validateInput(input);
        if(result == null){
            throw new IllegalArgumentException("RawCriticResult cannot be null");
        }
        if(result.issues() == null){
            throw new IllegalArgumentException("Issues in RawCriticResult cannot be null");
        }
        for(RawCriticIssue issue : result.issues()){
            validateIssue(issue, input);
        }

    }

    private void validateIssue(RawCriticIssue issue, SrsCriticInput input) {
        if(issue == null){
            throw new IllegalArgumentException("RawCriticIssue cannot be null");
        }
        if(issue.description() == null || issue.description().isBlank()){
            throw new IllegalArgumentException("RawCriticIssue description cannot be null or blank");
        }
        if(!isValidScore(issue.confidence())){
            throw new IllegalArgumentException("RawCriticIssue score must be between 0.0 and 1.0");
        }
        if(issue.requirementIds() == null){
            throw new IllegalArgumentException("RawCriticIssue relatedRequirementIds cannot be null");
        }
        for(String reqId : issue.requirementIds()){
            boolean exists = input.extractionResult().requirements().stream().anyMatch(req -> req.id().equals(reqId));
            if(!exists){
                throw new IllegalArgumentException("RawCriticIssue contains unknown requirement ID: " + reqId);
            }
        }

    }

    private boolean isValidScore(double score) {
        return Double.isFinite(score) && score >= 0.0 && score <= 1.0;
    }


}
