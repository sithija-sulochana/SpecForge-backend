
package com.specforge.ai.agents.extraction;

import com.specforge.ai.agents.extraction.dto.ExtractionInput;
import com.specforge.ai.agents.extraction.dto.ExtractionResult;
import com.specforge.ai.agents.extraction.dto.RawExtractionResult;
import com.specforge.ai.evidence.dto.ExtractionContext;
import com.specforge.ai.prompt.ExtractionPromptBuilder;
import com.specforge.ai.provider.LLMClient;
import com.specforge.ai.provider.SchemaLoader;
import com.specforge.ai.validation.ExtractionValidator;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;

@Component
public class ExtractionAgent {

    private final ExtractionPromptBuilder promptBuilder;
    private final LLMClient llmClient;
    private final ObjectMapper objectMapper;
    private final ExtractionValidator validator;
    private final RequirementMapper requirementMapper;
    private static final Logger log =
            LoggerFactory.getLogger(ExtractionAgent.class);
    private final SchemaLoader schemaLoader;
    private final JsonNode schema;

    public ExtractionAgent(
            ExtractionPromptBuilder promptBuilder,
            LLMClient llmClient,
            ObjectMapper objectMapper,
            ExtractionValidator validator,
            RequirementMapper requirementMapper, SchemaLoader schemaLoader
    ) {
        this.promptBuilder = promptBuilder;
        this.llmClient = llmClient;
        this.objectMapper = objectMapper;
        this.validator = validator;
        this.requirementMapper = requirementMapper;
        this.schemaLoader = schemaLoader;
        this.schema = schemaLoader.load("extraction-schema.json");
    }

    public ExtractionResult extract(ExtractionContext context) {

        String systemPrompt = promptBuilder.buildSystemPrompt();
        String userPrompt = promptBuilder.buildUserPrompt(context);

        // First AI call
        log.info("[Extraction] Starting first LLM request");

        long startTime = System.currentTimeMillis();
        String response = llmClient.generate(systemPrompt, userPrompt,schema);
        log.info("[Extraction] First response received in {} ms", System.currentTimeMillis() - startTime);

        try {
            // Attempt 1: Parse and validate the original AI response
            RawExtractionResult rawResult = parseValidate(response, context);


            // Convert validated AI result into application result
            return requirementMapper.toFinalResult(rawResult);

        } catch (Exception firstError) {

            String errorMessage = firstError.getMessage() == null ? "Unknown validation or parsing error" : firstError.getMessage();

            List<String> errors = List.of(errorMessage);

            String correctionPrompt =
                    promptBuilder.CorrectionPrompt(
                            response,
                            errors,
                            context
                    );

            // Second AI call for correction
            String correctedResponse = llmClient.generate(systemPrompt, correctionPrompt,schema);

            try {
                // Attempt 2
                RawExtractionResult correctedResult =
                        parseValidate(correctedResponse, context);

                return requirementMapper.toFinalResult(correctedResult);

            } catch (Exception secondError) {

                String secondMessage = secondError.getMessage() == null ? "Unknown correction error" : secondError.getMessage();

                throw new RuntimeException("Failed to extract valid requirements after one correction. "
                        + "First error: " + errorMessage
                        + ". Second error: " + secondMessage,
                        secondError
                );
            }
        }
    }

    private RawExtractionResult parseValidate(
            String response,
            ExtractionContext context
    ) throws Exception {

        System.out.println("AI Response: " + response);
        RawExtractionResult result = objectMapper.readValue(
                response,
                RawExtractionResult.class
        );

        validator.validate(result, context);

        return result;
    }
}
