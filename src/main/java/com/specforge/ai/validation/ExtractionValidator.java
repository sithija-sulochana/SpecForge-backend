package com.specforge.ai.validation;



import com.specforge.ai.agents.extraction.dto.ExtractionInput;
import com.specforge.ai.agents.extraction.dto.RawExtractionResult;
import com.specforge.ai.agents.extraction.dto.RawRequirement;
import org.springframework.stereotype.Component;

@Component
public class ExtractionValidator {

    public void validate(RawExtractionResult result, ExtractionInput input) {

        if (result == null) {
            throw new IllegalArgumentException("AI result is null");
        }

        if (input == null) {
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

        String sourceText = input.description();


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

            if (sourceText == null || !sourceText.contains(quote)) {
                throw new IllegalArgumentException(
                        "Source quote \"" + quote + "\" from requirement at index " + i + " does not exist in original input: " + sourceText
                );
            }
        }
    }
}
