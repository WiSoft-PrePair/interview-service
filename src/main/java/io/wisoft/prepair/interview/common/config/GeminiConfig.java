package io.wisoft.prepair.interview.common.config;

import com.google.genai.Client;
import com.google.genai.types.HttpOptions;
import com.google.genai.types.HttpRetryOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class GeminiConfig {

    @Bean
    public Client sttClient(
            @Value("${external.gemini.api-key}") String apiKey,
            @Value("${external.gemini.stt.timeout}") Duration timeout,
            @Value("${external.gemini.max-attempts}") int maxAttempts
    ) {
        return createClient(apiKey, timeout, maxAttempts);
    }

    @Bean
    public Client videoClient(
            @Value("${external.gemini.api-key}") String apiKey,
            @Value("${external.gemini.video.upload-timeout}") Duration timeout,
            @Value("${external.gemini.max-attempts}") int maxAttempts
    ) {
        return createClient(apiKey, timeout, maxAttempts);
    }

    private Client createClient(String apiKey, Duration timeout, int maxAttempts) {
        return Client.builder()
                .apiKey(apiKey)
                .httpOptions(HttpOptions.builder()
                        .apiVersion("v1beta")
                        .timeout(Math.toIntExact(timeout.toMillis()))
                        .retryOptions(HttpRetryOptions.builder()
                                .attempts(maxAttempts)
                                .build())
                        .build())
                .build();
    }
}
