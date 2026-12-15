package com.shubham.creditwise.config;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Optional LLM used to turn model explanations into plain English.
 * Set {@code creditwise.llm.provider} to openai or ollama; with "none" a template explanation is used.
 */
@Configuration
public class AiConfig {

    @Bean
    @ConditionalOnProperty(name = "creditwise.llm.provider", havingValue = "openai")
    public ChatLanguageModel openAiChatModel(@Value("${creditwise.llm.openai.api-key}") String apiKey,
                                             @Value("${creditwise.llm.openai.model:gpt-4o-mini}") String model) {
        return OpenAiChatModel.builder()
                .apiKey(apiKey)
                .modelName(model)
                .temperature(0.2)
                .timeout(Duration.ofSeconds(30))
                .build();
    }

    @Bean
    @ConditionalOnProperty(name = "creditwise.llm.provider", havingValue = "ollama")
    public ChatLanguageModel ollamaChatModel(@Value("${creditwise.llm.ollama.base-url:http://localhost:11434}") String baseUrl,
                                             @Value("${creditwise.llm.ollama.model:llama3.2}") String model) {
        return OllamaChatModel.builder()
                .baseUrl(baseUrl)
                .modelName(model)
                .temperature(0.2)
                .timeout(Duration.ofSeconds(60))
                .build();
    }
}
