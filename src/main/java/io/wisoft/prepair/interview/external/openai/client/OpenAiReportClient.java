package io.wisoft.prepair.interview.external.openai.client;

import datadog.trace.api.Trace;
import io.wisoft.prepair.interview.common.exception.BusinessException;
import io.wisoft.prepair.interview.common.exception.ErrorCode;
import io.wisoft.prepair.interview.external.openai.dto.GeneratedReport;
import io.wisoft.prepair.interview.external.openai.dto.ReportInput;
import io.wisoft.prepair.interview.external.openai.prompt.ReportPrompt;
import io.wisoft.prepair.interview.external.openai.support.CallType;
import io.wisoft.prepair.interview.external.openai.support.OpenAiChat;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OpenAiReportClient {

    private final OpenAiChat openAiChat;
    private final ReportPrompt reportPrompt;

    @Trace(
            operationName = "video.report",
            resourceName = "video.report.evaluation"
    )
    public GeneratedReport generate(List<ReportInput> inputs) {
        GeneratedReport report = openAiChat.call(
                CallType.REPORT,
                reportPrompt.system(),
                reportPrompt.user(inputs),
                new ParameterizedTypeReference<>() {
                });

        boolean invalid = !StringUtils.hasText(report.summary())
                || report.score() < 0
                || report.score() > 100;

        if (invalid) {
            log.atWarn().log("[OpenAI] 리포트 점수·총평 검증 실패");
            throw new BusinessException(ErrorCode.OPENAI_INVALID_RESPONSE);
        }

        return report;
    }
}
