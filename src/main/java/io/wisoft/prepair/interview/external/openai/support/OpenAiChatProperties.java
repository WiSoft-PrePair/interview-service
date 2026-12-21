package io.wisoft.prepair.interview.external.openai.support;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.Map;

@ConfigurationProperties(prefix = "spring.ai.openai.chat")
public record OpenAiChatProperties(
        Map<CallType, Duration> timeouts
) {
    public OpenAiChatProperties {
        for (CallType type : CallType.values()) {
            if (type == CallType.EMBEDDING) {
                continue;
            }

            if (timeouts == null || timeouts.get(type) == null) {
                throw new IllegalStateException("OpenAI 타임아웃 설정 누락: " + type);
            }
        }
    }

    public Duration timeoutOf(CallType type) {
        return timeouts.get(type);
    }
}
