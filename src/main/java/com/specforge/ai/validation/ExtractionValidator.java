package com.specforge.ai.validation;



import com.specforge.ai.agents.extraction.dto.ExtractionInput;
import com.specforge.ai.agents.extraction.dto.RawExtractionResult;
import com.specforge.ai.agents.extraction.dto.RawRequirement;
import com.specforge.ai.evidence.dto.ExtractionContext;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class ExtractionValidator {
    private final EvidenceValidator evidenceValidator;

    public ExtractionValidator(EvidenceValidator evidenceValidator) {
        this.evidenceValidator = evidenceValidator;
    }

    public void validate(RawExtractionResult result, ExtractionContext context) {

        if (result == null) {
            throw new IllegalArgumentException("AI result is null");
        }

        if (context == null) {
            throw new IllegalArgumentException("Extraction input is null");
        }

        if (result.actors() == null) {
            throw new IllegalArgumentException("Actors list cannot be null");
        }

        if (result.requirements() == null) {
            throw new IllegalArgumentException("Requirements list cannot be null");
        }

        if (result.assumptions() == null) {
            throw new IllegalArgumentException("Assumptions list cannot be null");
        }

        if (result.openQuestions() == null) {
            throw new IllegalArgumentException("Open questions list cannot be null");
        }


        if (result.requirements().isEmpty()) {

            if (!result.actors().isEmpty()) {
                throw new IllegalArgumentException(
                        "Actors must be empty when no requirements are extracted"
                );
            }

            if (!result.assumptions().isEmpty()) {
                throw new IllegalArgumentException(
                        "Assumptions must be empty when no requirements are extracted"
                );
            }

            if (!result.openQuestions().isEmpty()) {
                throw new IllegalArgumentException(
                        "Open questions must be empty when no requirements are extracted"
                );
            }

            return;
        }

        if (result.projectName() == null || result.projectName().isBlank()) {
            throw new IllegalArgumentException("Project name is missing");
        }

        // Validate actors
        for (String actor : result.actors()) {
            if (actor == null || actor.isBlank()) {
                throw new IllegalArgumentException("Actor cannot be blank");
            }
        }




        for (int i = 0; i < result.requirements().size(); i++) {

            RawRequirement requirement = result.requirements().get(i);

            if (requirement == null) {
                throw new IllegalArgumentException(
                        "Requirement at index " + i + " is null"
                );
            }

            if (requirement.title() == null || requirement.title().isBlank()) {
                throw new IllegalArgumentException(
                        "Requirement title is missing at index " + i
                );
            }

            if (requirement.description() == null
                    || requirement.description().isBlank()) {
                throw new IllegalArgumentException(
                        "Requirement description is missing at index " + i
                );
            }

            if (requirement.type() == null) {
                throw new IllegalArgumentException(
                        "Requirement type is missing at index " + i
                );
            }

            if (requirement.priority() == null) {
                throw new IllegalArgumentException(
                        "Requirement priority is missing at index " + i
                );
            }

            Double confidence = requirement.confidence();

            if (confidence == null
                    || !Double.isFinite(confidence)
                    || confidence < 0.0
                    || confidence > 1.0) {

                throw new IllegalArgumentException(
                        "Invalid confidence value at index " + i
                );
            }

            String quote = requirement.sourceQuote();

            if (quote == null || quote.isBlank()) {
                throw new IllegalArgumentException(
                        "Source quote is missing at index " + i
                );
            }
            evidenceValidator.validateReferences(context.workflowId(), requirement.evidenceReferences(), context.evidenceItems());
            if(!quote.equals(requirement.evidenceReferences().getFirst().sourceQuote())){
                throw new IllegalArgumentException("Source quote does not match the first evidence reference quote at index " + i);
            }

        }

    }
}
