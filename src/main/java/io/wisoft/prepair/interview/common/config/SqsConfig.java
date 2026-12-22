package io.wisoft.prepair.interview.common.config;

import io.awspring.cloud.autoconfigure.sqs.SqsAsyncClientCustomizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class SqsConfig {

    @Bean
    SqsAsyncClientCustomizer sqsAsyncClientCustomizer(
            @Value("${spring.cloud.aws.sqs.api-call-timeout}") Duration apiCallTimeout,
            @Value("${spring.cloud.aws.sqs.max-attempts}") int maxAttempts
    ) {
        return builder -> builder.overrideConfiguration(config -> config
                .apiCallTimeout(apiCallTimeout)
                .retryStrategy(retry -> retry.maxAttempts(maxAttempts))
        );
    }
}
