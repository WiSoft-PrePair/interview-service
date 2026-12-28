package io.wisoft.prepair.interview.external.gemini.client;

import com.google.genai.Client;
import com.google.genai.types.*;
import datadog.trace.api.Trace;
import io.wisoft.prepair.interview.external.gemini.dto.GeneratedReport;
import io.wisoft.prepair.interview.external.gemini.dto.ReportInput;
import io.wisoft.prepair.interview.external.gemini.prompt.ReportPrompt;
import io.wisoft.prepair.interview.external.gemini.support.ReportParser;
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
    private final ReportPrompt reportPrompt;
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
        List<Part> parts = new ArrayList<>();

        for (int i = 0; i < inputs.size(); i++) {
            ReportInput input = inputs.get(i);

            if (input.video() != null) {
                parts.add(Part.fromUri(input.video().uri(), input.video().mimeType()));
            }
            parts.add(Part.fromText(reportPrompt.answer(i + 1, input)));
        }

        GenerateContentConfig config = GenerateContentConfig.builder()
                .httpOptions(HttpOptions.builder()
                        .timeout(Math.toIntExact(reportTimeout.toMillis()))
                        .build())
                .systemInstruction(Content.fromParts(Part.fromText(reportPrompt.system())))
                .responseMimeType("application/json")
                .responseJsonSchema(reportPrompt.schema())
                .build();

        GenerateContentResponse response = videoClient.models.generateContent(
                model, Content.fromParts(parts.toArray(Part[]::new)), config
        );

        return reportParser.parse(response.text());
    }
}
