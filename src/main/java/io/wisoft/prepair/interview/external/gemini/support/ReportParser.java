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
        // 01. 응답 변환 | JSON → GeneratedReport
        GeneratedReport report;
        try {
            report = converter.convert(json);
        } catch (JacksonException e) {
            log.atWarn().log("[Gemini] 리포트 응답 변환 실패");
            throw new BusinessException(ErrorCode.GEMINI_INVALID_RESPONSE, e);
        }

        // 02. 필수 값 확인 | 점수와 총평은 리포트에 꼭 필요
        validate(report);

        // 03. 시선 확인 | 시선은 없어도 리포트 제공 가능
        if (!isValidGaze(report.gaze())) {
            log.atWarn().log("[Gemini] 리포트 시선 검증 실패 | 해당 항목 제외");
            return new GeneratedReport(
                    null, report.score(), report.summary()
            );
        }

        return report;
    }

    private void validate(GeneratedReport report) {
        boolean invalid = report.score() < 0
                || report.score() > 100
                || !StringUtils.hasText(report.summary());

        if (invalid) {
            log.atWarn().log("[Gemini] 리포트 점수·총평 검증 실패");
            throw new BusinessException(ErrorCode.GEMINI_INVALID_RESPONSE);
        }
    }

    private boolean isValidGaze(List<Integer> gaze) {
        return gaze != null
                && gaze.size() == GAZE_SIZE
                && gaze.stream().allMatch(value -> value != null && value >= 0);
    }
}
