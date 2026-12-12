package io.wisoft.prepair.interview.external.gemini.support;

import io.wisoft.prepair.interview.common.exception.BusinessException;
import io.wisoft.prepair.interview.common.exception.ErrorCode;
import io.wisoft.prepair.interview.external.gemini.dto.GeneratedVideoReport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import tools.jackson.core.JacksonException;

import java.util.List;

@Slf4j
@Component
public class VideoAnalysisParser {

    private static final int GAZE_SIZE = 9;

    private final BeanOutputConverter<GeneratedVideoReport> converter = new BeanOutputConverter<>(GeneratedVideoReport.class);

    public GeneratedVideoReport parse(String json) {
        // 01. 변환 | JSON 글자를 객체로
        GeneratedVideoReport report;

        try {
            report = converter.convert(json);
        } catch (JacksonException e) {
            log.warn("Gemini 영상 분석 응답 변환 실패: reason={}, json={}", e.getOriginalMessage(), json);
            throw new BusinessException(ErrorCode.GEMINI_INVALID_RESPONSE, e);
        }

        // 02. 검증 | 시선 9칸·음수 없음, 점수 0~100, 문장 비어 있지 않음
        List<Integer> gaze = report.gaze();

        boolean invalid = gaze == null || gaze.size() != GAZE_SIZE
                || gaze.stream().anyMatch(value -> value == null || value < 0)
                || report.score() < 0 || report.score() > 100
                || !StringUtils.hasText(report.gazeComment())
                || !StringUtils.hasText(report.summary());

        if (invalid) {
            log.warn("Gemini 영상 분석 응답 검증 실패: report={}", report);
            throw new BusinessException(ErrorCode.GEMINI_INVALID_RESPONSE);
        }

        return report;
    }
}
