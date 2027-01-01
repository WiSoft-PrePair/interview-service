package io.wisoft.prepair.interview.external.gemini.support;

import io.wisoft.prepair.interview.common.exception.BusinessException;
import io.wisoft.prepair.interview.common.exception.ErrorCode;
import io.wisoft.prepair.interview.external.gemini.dto.GeneratedGaze;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;

import java.util.List;

@Slf4j
@Component
public class GazeParser {

    private static final int GAZE_SIZE = 9;

    private final BeanOutputConverter<GeneratedGaze> converter = new BeanOutputConverter<>(GeneratedGaze.class);

    public List<Integer> parse(String json) {
        // 01. 응답 변환 | JSON → 시선 비율
        List<Integer> gaze;
        try {
            gaze = converter.convert(json).gaze();
        } catch (JacksonException e) {
            log.atWarn().log("[Gemini] 시선 응답 변환 실패");
            throw new BusinessException(ErrorCode.GEMINI_INVALID_RESPONSE, e);
        }

        // 02. 시선 확인 | 얼굴이 안 보여 비어 있거나 형식이 틀리면 제외
        if (!isValidGaze(gaze)) {
            log.atWarn().log("[Gemini] 시선 검증 실패 | 해당 항목 제외");
            return null;
        }

        return gaze;
    }

    private boolean isValidGaze(List<Integer> gaze) {
        return gaze != null
                && gaze.size() == GAZE_SIZE
                && gaze.stream().allMatch(value -> value != null && value >= 0);
    }
}
