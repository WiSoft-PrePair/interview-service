package io.wisoft.prepair.interview.external.openai.support;

import com.openai.errors.OpenAIException;
import com.openai.models.completions.CompletionUsage;
import io.wisoft.prepair.interview.common.exception.BusinessException;
import io.wisoft.prepair.interview.common.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ResponseEntity;
import org.springframework.ai.chat.metadata.EmptyUsage;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import tools.jackson.core.JacksonException;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Component
public class OpenAiChat {

    private final ChatClient chatClient;
    private final OpenAiChatProperties properties;

    public OpenAiChat(ChatClient.Builder builder, OpenAiChatProperties properties) {
        this.chatClient = builder.build();
        this.properties = properties;
    }

    public <T> T call(CallType type, String system, String user, ParameterizedTypeReference<T> responseType) {
        long start = System.nanoTime();

        try {
            // 01. 호출 | 형식을 지정하고 응답을 객체로 받음
            ResponseEntity<ChatResponse, T> result = prompt(
                    OpenAiChatOptions.builder().timeout(properties.timeoutOf(type)), system, user)
                    .call()
                    .responseEntity(responseType, ChatClient.EntityParamSpec::useProviderStructuredOutput);

            // 02. 검증 | 응답이나 객체가 비면 실패
            if (result.response() == null || result.entity() == null) {
                throw new BusinessException(ErrorCode.OPENAI_INVALID_RESPONSE);
            }

            // 03. 기록 | 걸린 시간과 토큰 수
            logUsage(type, start, result.response().getMetadata().getUsage());
            return result.entity();

        } catch (OpenAIException e) {
            throw apiError(type, start, e);

        } catch (JacksonException e) {
            log.atWarn()
                    .addKeyValue("type", type)
                    .addKeyValue("durationMs", elapsed(start))
                    .log("[OpenAI] 응답 변환 실패");
            throw new BusinessException(ErrorCode.OPENAI_INVALID_RESPONSE, e);
        }
    }

    public Flux<String> stream(CallType type, String system, String user, Class<?> responseFormat) {
        long start = System.nanoTime();

        // 01. 형식 | 응답 JSON 모양을 스키마로 변환
        String schema = new BeanOutputConverter<>(responseFormat).getJsonSchema();
        AtomicReference<Usage> usage = new AtomicReference<>(new EmptyUsage());

        // 02. 호출 | 조각 글자만 흘려보내고, 끝나면 기록, 실패하면 BusinessException
        return prompt(OpenAiChatOptions.builder()
                .timeout(properties.timeoutOf(type))
                .outputSchema(schema), system, user)
                .stream()
                .chatResponse()
                .doOnNext(response -> usage.set(response.getMetadata().getUsage()))
                .mapNotNull(response -> response.getResult() == null ? null : response.getResult().getOutput().getText())
                .doOnComplete(() -> logUsage(type, start, usage.get()))
                .onErrorMap(OpenAIException.class, e -> apiError(type, start, e));
    }

    private ChatClient.ChatClientRequestSpec prompt(OpenAiChatOptions.Builder options, String system, String user) {
        return chatClient.prompt()
                .options(options)
                .system(system)
                .user(user);
    }

    private void logUsage(CallType type, long start, Usage usage) {
        log.atInfo()
                .addKeyValue("type", type)
                .addKeyValue("durationMs", elapsed(start))
                .addKeyValue("inputTokens", usage.getPromptTokens())
                .addKeyValue("outputTokens", usage.getCompletionTokens())
                .addKeyValue("reasoningTokens", reasoningTokens(usage))
                .log("[OpenAI] 호출 완료");
    }

    private BusinessException apiError(CallType type, long start, OpenAIException e) {
        log.atWarn()
                .addKeyValue("type", type)
                .addKeyValue("durationMs", elapsed(start))
                .addKeyValue("error", e.getClass().getSimpleName())
                .log("[OpenAI] 호출 실패");

        return new BusinessException(ErrorCode.OPENAI_API_ERROR, e);
    }

    private long elapsed(long start) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
    }

    private Long reasoningTokens(Usage usage) {
        if (usage.getNativeUsage() instanceof CompletionUsage nativeUsage) {
            return nativeUsage.completionTokensDetails()
                    .flatMap(CompletionUsage.CompletionTokensDetails::reasoningTokens)
                    .orElse(null);
        }
        return null;
    }
}
