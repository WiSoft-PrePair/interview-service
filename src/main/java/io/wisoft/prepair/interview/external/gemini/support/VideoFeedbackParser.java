package io.wisoft.prepair.interview.external.gemini.support;

import io.wisoft.prepair.interview.external.gemini.dto.GeneratedVideoFeedback;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import tools.jackson.core.JacksonException;

import java.util.Map;

@Slf4j
@Component
public class VideoFeedbackParser {

    private static final int GAZE_CELLS = 9;

    private final BeanOutputConverter<GeneratedVideoFeedback> converter = new BeanOutputConverter<>(GeneratedVideoFeedback.class);

    public Map<String, Object> schema() {
        return converter.getJsonSchemaMap();
    }

    public GeneratedVideoFeedback parse(String json) {
        // 01. 응답 확인 | 안전 필터·빈 후보면 text()가 null
        if (!StringUtils.hasText(json)) {
            throw new IllegalStateException("Gemini 응답이 비어 있음");
        }

        // 02. 변환 | JSON 글자를 객체로
        GeneratedVideoFeedback feedback;

        try {
            feedback = converter.convert(json);
        } catch (JacksonException e) {
            log.warn("Gemini 화상 피드백 변환 실패: reason={}, json={}", e.getOriginalMessage(), json);
            throw new IllegalStateException("Gemini 응답 변환 실패", e);
        }

        // 03. 검증 | 전사문이 없거나 시선이 9칸이 아니면 실패
        boolean invalid = !StringUtils.hasText(feedback.transcript())
                || feedback.gaze() == null
                || feedback.gaze().size() != GAZE_CELLS;

        if (invalid) {
            log.warn("Gemini 화상 피드백 검증 실패: feedback={}", feedback);
            throw new IllegalStateException("Gemini 응답 검증 실패");
        }

        return feedback;
    }
}
