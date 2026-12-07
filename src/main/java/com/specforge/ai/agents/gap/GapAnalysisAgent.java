package com.specforge.ai.agents.gap;

import com.specforge.ai.agents.gap.dto.GapAnalysisInput;
import com.specforge.ai.agents.gap.dto.GapAnalysisResult;
import com.specforge.ai.agents.gap.dto.RawGapAnalysisResult;
import com.specforge.ai.prompt.GapAnalysisPromptBuilder;
import com.specforge.ai.provider.LLMClient;
import com.specforge.ai.provider.SchemaLoader;
import com.specforge.ai.validation.GapAnalysisValidator;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class GapAnalysisAgent {
    private final LLMClient llmClient;
    private final ObjectMapper objectMapper;
    private final GapAnalysisPromptBuilder gapAnalysisPromptBuilder;
    private final GapAnalysisValidator gapAnalysisValidator;
    private final GapAnalysisMapper mapper;
    private final SchemaLoader schemaLoader;
    private final JsonNode schema;
    private static final Logger log =
            LoggerFactory.getLogger(GapAnalysisAgent.class);

    private static final String SYSTEM_PROMPT =
            "You are a senior requirements gap analyst.";
    public GapAnalysisAgent(LLMClient llmClient, ObjectMapper objectMapper, GapAnalysisPromptBuilder gapAnalysisPromptBuilder, GapAnalysisValidator gapAnalysisValidator, GapAnalysisMapper mapper, SchemaLoader schemaLoader) {
        this.llmClient = llmClient;
        this.objectMapper = objectMapper;
        this.gapAnalysisPromptBuilder = gapAnalysisPromptBuilder;
        this.gapAnalysisValidator = gapAnalysisValidator;
        this.mapper = mapper;
        this.schemaLoader = schemaLoader;
        this.schema = schemaLoader.load("gap-analysis-schema.json");
    }

    public GapAnalysisResult execute(GapAnalysisInput input) {


        gapAnalysisValidator.validateInput(input);


        String prompt =
                gapAnalysisPromptBuilder.buildPrompt(input);

        log.info("[Gap Analysis] Starting first LLM request");


        String response = llmClient.generate(SYSTEM_PROMPT, prompt,schema);

        log.info("[Gap Analysis] First response received");

        RawGapAnalysisResult rawResult;

        try {


            rawResult = parseAndValidate(response, input);

            log.info("[Gap Analysis] Raw validation successful");

        } catch (Exception firstError) {

            String error = firstError.getMessage() == null
                    ? "Unknown parsing or validation error"
                    : firstError.getMessage();

            log.warn("[Gap Analysis] First attempt failed: {}", error);


            String correctionPrompt =
                    gapAnalysisPromptBuilder.buildCorrectionPrompt(
                            input,
                            response,
                            error
                    );

            log.info("[Gap Analysis] Starting correction request");

            String correctedResponse = llmClient.generate(
                    SYSTEM_PROMPT,
                    correctionPrompt,
                    schema
            );

            try {


                rawResult = parseAndValidate(correctedResponse,input);

                log.info("[Gap Analysis] Correction successful");

            } catch (Exception secondError) {

                throw new RuntimeException(
                        "Gap analysis failed after one correction. "
                                + "First error: " + error
                                + ". Second error: "
                                + secondError.getMessage(),
                        secondError
                );
            }
        }

        // 8. Map valid raw result
        GapAnalysisResult result =
                mapper.toFinalResult(rawResult);

        // 9. Validate final result
        gapAnalysisValidator.validateOutput(result, input);

        log.info("[Gap Analysis] Completed successfully");

        return result;
    }
    private RawGapAnalysisResult parseAndValidate(
            String response, GapAnalysisInput input
    ) {

        RawGapAnalysisResult rawResult = objectMapper.readValue(response, RawGapAnalysisResult.class);

        gapAnalysisValidator.validateRawOutput(rawResult);
        GapAnalysisResult result = mapper.toFinalResult(rawResult);
        gapAnalysisValidator.validateOutput(result, input);

        return rawResult;
    }

}
