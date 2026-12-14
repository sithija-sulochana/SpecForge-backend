package com.specforge.ai.agents.analyst;

import com.specforge.ai.agents.analyst.dto.AnalystInput;
import com.specforge.ai.agents.analyst.dto.RawAnalystResult;
import com.specforge.ai.agents.extraction.dto.ExtractionResult;
import com.specforge.ai.prompt.AnalystPromptBuilder;
import com.specforge.ai.provider.LLMClient;
import com.specforge.ai.provider.SchemaLoader;
import com.specforge.ai.validation.AnalystValidator;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Component
public class AnalystAgent {
    private final LLMClient llmClient;
    private final AnalystPromptBuilder analystPromptBuilder;
    private final AnalystValidator analystValidator;
    private final ObjectMapper objectMapper;
    private final SchemaLoader schemaLoader;
    private final JsonNode schema;

    public AnalystAgent(LLMClient llmClient, AnalystPromptBuilder analystPromptBuilder, AnalystValidator analystValidator, ObjectMapper objectMapper, SchemaLoader schemaLoader) {
        this.llmClient = llmClient;
        this.analystPromptBuilder = analystPromptBuilder;
        this.analystValidator = analystValidator;
        this.objectMapper = objectMapper;
        this.schemaLoader = schemaLoader;
        this.schema = schemaLoader.load("analyst-schema.json");
    }

    public RawAnalystResult analyze(AnalystInput input) {

        ExtractionResult extractionResult = input.extractionResult();
        analystValidator.validateInput(extractionResult);

        String userPrompt = analystPromptBuilder.buildUserPrompt(input);
        String sysPrompt = analystPromptBuilder.buildSystemPrompt();

        String aiResponse = llmClient.generate(sysPrompt, userPrompt, schema);


        RawAnalystResult rawAnalystResult;
        try {
            rawAnalystResult = objectMapper.readValue(aiResponse, RawAnalystResult.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse AI response: " + e.getMessage(), e);
        }


        analystValidator.validateOutput(rawAnalystResult, extractionResult);

        return rawAnalystResult;
    }
}
