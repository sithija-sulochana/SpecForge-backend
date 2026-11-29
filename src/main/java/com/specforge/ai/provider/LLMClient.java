package com.specforge.ai.provider;

import com.specforge.ai.provider.dto.OllamaChatRequest;
import com.specforge.ai.provider.dto.OllamaChatResponse;
import com.specforge.ai.provider.dto.OllamaMessage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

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
    public String generate(String systemPrompt, String userPrompt){
        List<OllamaMessage> messages = List.of(
                new OllamaMessage("system", systemPrompt),
                new OllamaMessage("user", userPrompt)
        );
        OllamaChatRequest request = new OllamaChatRequest(model,false, messages,"json", Map.of("temperature", 0.3));
        OllamaChatResponse response = restClient.post().uri("/api/chat")
                .body(request)
                .retrieve()
                .body(OllamaChatResponse.class);
        if(response == null || response.message() == null){
            throw new RuntimeException("Invalid response from LLM");
        }
        return response.message().content();
    }
}
