package io.wisoft.prepair.interview.external.gemini.support;

import io.wisoft.prepair.interview.common.exception.BusinessException;
import io.wisoft.prepair.interview.common.exception.ErrorCode;
import io.wisoft.prepair.interview.external.gemini.dto.GeneratedReport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import tools.jackson.core.JacksonException;

import java.util.List;

@Slf4j
@Component
public class ReportParser {

    private static final int GAZE_SIZE = 9;

    private final BeanOutputConverter<GeneratedReport> converter = new BeanOutputConverter<>(GeneratedReport.class);

    public GeneratedReport parse(String json) {
        // 01. 변환 | JSON 글자를 객체로
        GeneratedReport report;
        try {
            report = converter.convert(json);
        } catch (JacksonException e) {
            log.atWarn().log("[Gemini] 리포트 응답 변환 실패");
            throw new BusinessException(ErrorCode.GEMINI_INVALID_RESPONSE, e);
        }

        // 02. 핵심 평가 검증 | 점수와 총평이 유효하지 않으면 리포트 재시도
        if (report.score() < 0 || report.score() > 100
                || !StringUtils.hasText(report.summary())) {
            log.atWarn().log("[Gemini] 리포트 점수·총평 검증 실패");
            throw new BusinessException(ErrorCode.GEMINI_INVALID_RESPONSE);
        }

        // 03. 시선 검증 | 시선이 유효하지 않아도 점수와 총평 유지
        List<Integer> gaze = report.gaze();

        if (gaze == null || gaze.size() != GAZE_SIZE
                || gaze.stream().anyMatch(value -> value == null || value < 0)) {
            log.atWarn().log("[Gemini] 리포트 시선 검증 실패 | 해당 항목 제외");
            return new GeneratedReport(null, report.score(), report.summary());
        }

        return report;
    }
}