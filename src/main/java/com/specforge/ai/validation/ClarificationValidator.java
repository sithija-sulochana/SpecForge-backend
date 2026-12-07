package com.specforge.ai.validation;

import com.specforge.ai.enums.WorkflowStatus;
import com.specforge.ai.orchestration.dto.ClarificationAnswer;
import com.specforge.ai.orchestration.dto.ClarificationRequest;
import com.specforge.ai.orchestration.state.WorkflowState;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
@Component
public class ClarificationValidator {
    public void validate(WorkflowState state, ClarificationRequest request){
        if(state == null ){
            throw new IllegalArgumentException("Workflow state cannot be null");
        }
        if (state.getStatus() != WorkflowStatus.WAITING_FOR_CLARIFICATION) {
            throw new IllegalArgumentException(
                    "Workflow must be waiting for clarification"
            );
        }
        if(request == null){
            throw new IllegalArgumentException("Clarification request cannot be null");
        }
        if(request.answers() == null || request.answers().isEmpty()){
            throw new IllegalArgumentException("Clarification answers cannot be null or empty");
        }
        if(state.getGapAnalysisResult() == null || state.getGapAnalysisResult().gaps() == null){
            throw new IllegalArgumentException("Gap analysis result cannot be null");
        }

        Set<String> submittedGapIds = new HashSet<>();
        for(ClarificationAnswer answer : request.answers()){
            if(!submittedGapIds.add(answer.gapId())){
                throw new IllegalArgumentException("Duplicate gapId found in clarification answers: " + answer.gapId());
            }
            if (answer == null) {
                throw new IllegalArgumentException(
                        "Clarification answer cannot be null"
                );
            }

            if (answer.gapId() == null || answer.gapId().isBlank()) {
                throw new IllegalArgumentException(
                        "Gap ID cannot be blank"
                );
            }

            if (answer.answer() == null || answer.answer().isBlank()) {
                throw new IllegalArgumentException(
                        "Clarification answer cannot be blank"
                );
            }
            Set<String> validateGapIds = state.getGapAnalysisResult().gaps().stream()
                    .map(gap -> gap.gapId())
                    .collect(Collectors.toSet());
            if(!validateGapIds.contains(answer.gapId())){
                throw new IllegalArgumentException("Clarification answers contain invalid gapIds");
            }

        }
        Set<String> blockingGapIds = state.getGapAnalysisResult().gaps().stream()
                .filter(gap -> gap.blocking())
                .map(gap -> gap.gapId())
                .collect(Collectors.toSet());

        if (!submittedGapIds.containsAll(blockingGapIds)) {
            throw new IllegalArgumentException("All blocking gaps must be answered");
        }
        Set<String> missingGapIds = new HashSet<>(blockingGapIds);

        missingGapIds.removeAll(submittedGapIds);

        if (!missingGapIds.isEmpty()) {
            throw new IllegalArgumentException("Unanswered blocking gaps: " + missingGapIds);
        }


    }
}
