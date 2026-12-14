package com.specforge.ai.agents.gap;

import com.specforge.ai.agents.gap.dto.GapAnalysisInput;
import com.specforge.ai.agents.gap.dto.GapAnalysisResult;
import com.specforge.ai.agents.gap.dto.RawGapAnalysisResult;
import com.specforge.ai.prompt.GapAnalysisPromptBuilder;
import com.specforge.ai.provider.LLMClient;
import com.specforge.ai.validation.GapAnalysisValidator;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class GapAnalysisAgent {
    private final LLMClient llmClient;
    private final ObjectMapper objectMapper;
    private final GapAnalysisPromptBuilder gapAnalysisPromptBuilder;
    private final GapAnalysisValidator gapAnalysisValidator;
    private final GapAnalysisMapper mapper;
    public GapAnalysisAgent(LLMClient llmClient, ObjectMapper objectMapper, GapAnalysisPromptBuilder gapAnalysisPromptBuilder, GapAnalysisValidator gapAnalysisValidator, GapAnalysisMapper mapper) {
        this.llmClient = llmClient;
        this.objectMapper = objectMapper;
        this.gapAnalysisPromptBuilder = gapAnalysisPromptBuilder;
        this.gapAnalysisValidator = gapAnalysisValidator;
        this.mapper = mapper;
    }

    public GapAnalysisResult execute(GapAnalysisInput input){
        //Validate input
        gapAnalysisValidator.validateInput(input);
        String prompt = gapAnalysisPromptBuilder.buildPrompt(input);
        String response = llmClient.generate( "You are a requirements gap analyst.",prompt);
        System.out.println("LLM Response: " + response);
        RawGapAnalysisResult rawResult = objectMapper.readValue(response, RawGapAnalysisResult.class);
        System.out.println("Deserialized Result "+ rawResult);
        GapAnalysisResult result = mapper.toFinalResult(rawResult);
        gapAnalysisValidator.validateOutput(result, input);
        return result;
    }

}
