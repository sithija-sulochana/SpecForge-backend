package com.specforge.ai.agents.analyst;

import com.specforge.ai.agents.analyst.dto.RawAnalystResult;
import com.specforge.ai.agents.extraction.dto.ExtractionResult;
import com.specforge.ai.prompt.AnalystPromptBuilder;
import com.specforge.ai.provider.LLMClient;
import com.specforge.ai.validation.AnalystValidator;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class AnalystAgent {
    private final LLMClient llmClient;
    private final AnalystPromptBuilder analystPromptBuilder;
    private final AnalystValidator analystValidator;
    private final ObjectMapper objectMapper;

    public AnalystAgent(LLMClient llmClient, AnalystPromptBuilder analystPromptBuilder, AnalystValidator analystValidator, ObjectMapper objectMapper) {
        this.llmClient = llmClient;
        this.analystPromptBuilder = analystPromptBuilder;
        this.analystValidator = analystValidator;
        this.objectMapper = objectMapper;
    }

    public RawAnalystResult analyze(ExtractionResult extractionResult) {

        analystValidator.validateInput(extractionResult);

        String userPrompt = analystPromptBuilder.buildUserPrompt(extractionResult);
        String sysPrompt = analystPromptBuilder.buildSystemPrompt();

        String aiResponse = llmClient.generate(sysPrompt, userPrompt);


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
