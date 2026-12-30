package io.wisoft.prepair.interview.external.gemini.client;

import com.google.genai.Client;
import com.google.genai.types.*;
import datadog.trace.api.Trace;
import io.wisoft.prepair.interview.external.gemini.dto.GeneratedReport;
import io.wisoft.prepair.interview.external.gemini.dto.ReportInput;
import io.wisoft.prepair.interview.external.gemini.prompt.VideoSessionReportPrompt;
import io.wisoft.prepair.interview.external.gemini.support.ReportParser;
import io.wisoft.prepair.interview.video.entity.vo.PreparedVideo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GeminiReportClient {

    private final Client videoClient;
    private final VideoSessionReportPrompt videoSessionReportPrompt;
    private final ReportParser reportParser;

    @Value("${external.gemini.video.model}")
    private String model;

    @Value("${external.gemini.video.report-timeout}")
    private Duration reportTimeout;

    @Trace(
            operationName = "video.report",
            resourceName = "video.report.evaluation"
    )
    public GeneratedReport generate(List<ReportInput> inputs) {
        // 01. 내용 담기 | 평가할 답변과 평가 규칙
        Content content = toContent(inputs);
        Content systemInstruction = Content.fromParts(Part.fromText(videoSessionReportPrompt.system()));

        // 02. 응답 설정 | 제한 시간과 JSON 형식 지정
        GenerateContentConfig config = GenerateContentConfig.builder()
                .httpOptions(HttpOptions.builder()
                        .timeout(Math.toIntExact(reportTimeout.toMillis()))
                        .build())
                .systemInstruction(systemInstruction)
                .responseMimeType("application/json")
                .responseJsonSchema(videoSessionReportPrompt.schema())
                .build();

        // 03. 리포트 요청 | 답변 전체를 한 번에 평가
        GenerateContentResponse response = videoClient.models.generateContent(
                model,
                content,
                config
        );

        return reportParser.parse(response.text());
    }

    private Content toContent(List<ReportInput> inputs) {
        List<Part> parts = new ArrayList<>();

        for (int i = 0; i < inputs.size(); i++) {
            ReportInput input = inputs.get(i);
            PreparedVideo video = input.video();

            if (video != null) {
                parts.add(Part.fromUri(video.uri(), video.mimeType()));
            }

            parts.add(Part.fromText(
                    videoSessionReportPrompt.answer(i + 1, input))
            );
        }

        return Content.fromParts(parts.toArray(Part[]::new));
    }
}
