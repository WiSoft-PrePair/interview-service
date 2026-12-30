package io.wisoft.prepair.interview.external.openai.client;

import datadog.trace.api.Trace;
import io.wisoft.prepair.interview.common.exception.BusinessException;
import io.wisoft.prepair.interview.common.exception.ErrorCode;
import io.wisoft.prepair.interview.external.openai.dto.GeneratedVideoFeedback;
import io.wisoft.prepair.interview.external.openai.prompt.VideoAnswerFeedbackPrompt;
import io.wisoft.prepair.interview.external.openai.support.CallType;
import io.wisoft.prepair.interview.external.openai.support.OpenAiChat;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Slf4j
@Component
@RequiredArgsConstructor
public class OpenAiVideoFeedbackClient {

    private final OpenAiChat openAiChat;
    private final VideoAnswerFeedbackPrompt videoAnswerFeedbackPrompt;

    @Trace(
            operationName = "video.answer",
            resourceName = "video.answer.feedback"
    )
    public GeneratedVideoFeedback generate(String question, String transcript) {
        GeneratedVideoFeedback feedback = openAiChat.call(
                CallType.VIDEO_FEEDBACK,
                videoAnswerFeedbackPrompt.system(),
                videoAnswerFeedbackPrompt.user(question, transcript),
                new ParameterizedTypeReference<>() {
                });

        boolean invalid = !StringUtils.hasText(feedback.guide())
                || !StringUtils.hasText(feedback.improvedAnswer());

        if (invalid) {
            log.atWarn().log("[OpenAI] 화상 피드백 응답 검증 실패");
            throw new BusinessException(ErrorCode.OPENAI_INVALID_RESPONSE);
        }

        return feedback;
    }
}
