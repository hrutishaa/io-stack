package com.hrutishaa.iostack.config;

import com.hrutishaa.iostack.llm.OpenAiCompatibleAnswerEngine;
import com.hrutishaa.iostack.qa.AnswerEngine;
import com.hrutishaa.iostack.qa.ExtractiveAnswerEngine;
import java.net.URI;
import java.net.http.HttpClient;
import java.time.Duration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AnswerEngineConfig {

    @Bean
    @ConditionalOnProperty(prefix = "io.llm", name = "enabled", havingValue = "true")
    AnswerEngine languageModel(IoProperties properties) {
        IoProperties.Llm llm = properties.getLlm();
        OpenAiCompatibleAnswerEngine.requireKey(llm.getApiKey());
        HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        return new OpenAiCompatibleAnswerEngine(http, URI.create(normalizeBase(llm.getBaseUrl())), llm.getModel(), llm.getApiKey());
    }

    @Bean
    @ConditionalOnProperty(prefix = "io.llm", name = "enabled", havingValue = "false", matchIfMissing = true)
    AnswerEngine extractiveAnswerEngine() {
        return new ExtractiveAnswerEngine();
    }

    private static String normalizeBase(String baseUrl) {
        String value = baseUrl == null || baseUrl.isBlank() ? "https://api.openai.com/v1" : baseUrl.trim();
        return value.endsWith("/") ? value : value + "/";
    }
}
