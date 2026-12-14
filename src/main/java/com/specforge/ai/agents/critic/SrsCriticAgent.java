package com.specforge.ai.agents.critic;

import com.specforge.ai.agents.critic.dto.RawCriticResult;
import com.specforge.ai.agents.critic.dto.SrsCriticInput;
import com.specforge.ai.agents.critic.dto.SrsCriticResult;
import com.specforge.ai.prompt.SrsCriticPromptBuilder;
import com.specforge.ai.provider.LLMClient;
import com.specforge.ai.provider.SchemaLoader;
import com.specforge.ai.validation.SrsCriticValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Component
public class SrsCriticAgent {
    private final LLMClient llmClient;
    private final ObjectMapper objectMapper;
    private final SrsCriticPromptBuilder promptBuilder;
    private final SrsCriticValidator validator;
    private final SrsCriticMapper mapper;
    private final SchemaLoader schemaLoader;
    private final JsonNode schema;

    private static final Logger log =
            LoggerFactory.getLogger(SrsCriticAgent.class);

    public SrsCriticAgent(LLMClient llmClient, ObjectMapper objectMapper, SrsCriticPromptBuilder promptBuilder, SrsCriticValidator validator, SrsCriticMapper mapper, SchemaLoader schemaLoader) {
        this.llmClient = llmClient;
        this.objectMapper = objectMapper;
        this.promptBuilder = promptBuilder;
        this.validator = validator;
        this.mapper = mapper;
        this.schemaLoader = schemaLoader;
        this.schema = schemaLoader.load("srs-critic-schema.json");
    }
    public SrsCriticResult execute(SrsCriticInput input) {
        log.info("Starting SRS critic evaluation");
        long startTime = System.nanoTime();
        System.out.println("St");
        validator.validateInput(input);
        String prompt = promptBuilder.buildPrompt(input);
        String response = llmClient.generate("You are a software requirements specification critic.", prompt,schema);
        RawCriticResult rawCriticResult = objectMapper.readValue(response, RawCriticResult.class);
        validator.validateResult(rawCriticResult, input);
        SrsCriticResult result = mapper.map(rawCriticResult, input.extractionResult().projectName());

        long durationMs = (System.nanoTime() - startTime) / 1_000_000;

        log.info(
                "Critic completed in {} ms. Score: {}, Revision required: {}",
                durationMs,
                result.overallScore(),
                result.requiresRevision()
        );
        return result;
    }
}
