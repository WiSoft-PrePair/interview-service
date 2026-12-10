package io.wisoft.prepair.interview.common.config;

import com.google.genai.Client;
import com.google.genai.types.HttpOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class GeminiConfig {

    @Bean
    public Client geminiClient(
            @Value("${external.gemini.api-key}") String apiKey,
            @Value("${external.gemini.timeout}") Duration timeout
    ) {
        return Client.builder()
                .apiKey(apiKey)
                .httpOptions(HttpOptions.builder()
                        .apiVersion("v1beta")
                        .timeout((int) timeout.toMillis())
                        .build())
                .build();
    }
}
