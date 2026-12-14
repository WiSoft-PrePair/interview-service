package io.wisoft.prepair.interview.external.openai.support;

import io.wisoft.prepair.interview.common.exception.BusinessException;
import io.wisoft.prepair.interview.common.exception.ErrorCode;
import io.wisoft.prepair.interview.external.openai.dto.GeneratedFeedback;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import tools.jackson.core.JacksonException;

@Slf4j
@Component
public class FeedbackParser {

    private final BeanOutputConverter<GeneratedFeedback> converter = new BeanOutputConverter<>(GeneratedFeedback.class);

    public GeneratedFeedback parse(String json) {
        // 01. 변환 | JSON 글자를 객체로
        GeneratedFeedback feedback;

        try {
            feedback = converter.convert(json);
        } catch (JacksonException e) {
            log.warn("OpenAI 피드백 응답 변환 실패: reason={}, length={}, json={}", e.getOriginalMessage(), json.length(), json);
            throw new BusinessException(ErrorCode.OPENAI_INVALID_RESPONSE, e);
        }

        // 02. 검증 | summary·guide가 없거나 점수가 1~100이 아니면 실패
        boolean invalid = !StringUtils.hasText(feedback.summary())
                || !StringUtils.hasText(feedback.guide())
                || feedback.score() == null
                || feedback.score() < 1
                || feedback.score() > 100;

        if (invalid) {
            log.warn("OpenAI 피드백 응답 검증 실패: feedback={}", feedback);
            throw new BusinessException(ErrorCode.OPENAI_INVALID_RESPONSE);
        }

        return feedback;
    }
}
