package com.specforge.ai.provider;

import com.github.victools.jsonschema.generator.SchemaBuilder;
import com.specforge.ai.provider.dto.OllamaChatRequest;
import com.specforge.ai.provider.dto.OllamaChatResponse;
import com.specforge.ai.provider.dto.OllamaMessage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Component
public class LLMClient {
    private final RestClient restClient;
    private final String model;

    public LLMClient(
            RestClient.Builder restClientBuilder,
            @Value("${ollama.base-url:http://localhost:11434}") String baseUrl,
            @Value("${ollama.model:qwen3:8b}") String model
    ) {
        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .build();

        this.model = model;
    }
    public String generate(String systemPrompt, String userPrompt, JsonNode schema){
        List<OllamaMessage> messages = List.of(
                new OllamaMessage("system", systemPrompt),
                new OllamaMessage("user", userPrompt)

        );
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(10));
        requestFactory.setReadTimeout(Duration.ofSeconds(30));

        OllamaChatRequest request = new OllamaChatRequest(model,false, messages,schema, Map.of("temperature", 0.0,"num_predict", 4096, "num_ctx", 8192), false);
        OllamaChatResponse response = restClient.post().uri("/api/chat")
                .body(request)
                .retrieve()
                .body(OllamaChatResponse.class);
        if(response == null || response.message() == null){
            throw new RuntimeException("Invalid response from LLM");
        }

        String content =  response.message().content();
        if(content == null || content.isBlank()){
            throw new IllegalStateException("Empty LLM response. ");
        }

        return content;

    }
}
