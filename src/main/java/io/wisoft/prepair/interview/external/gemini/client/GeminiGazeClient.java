package io.wisoft.prepair.interview.external.gemini.client;

import com.google.genai.Client;
import com.google.genai.types.*;
import datadog.trace.api.Trace;
import io.wisoft.prepair.interview.external.gemini.prompt.GazePrompt;
import io.wisoft.prepair.interview.external.gemini.support.GazeParser;
import io.wisoft.prepair.interview.video.entity.vo.PreparedVideo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GeminiGazeClient {

    private final Client videoClient;
    private final GazePrompt gazePrompt;
    private final GazeParser gazeParser;

    @Value("${external.gemini.video.model}")
    private String model;

    @Value("${external.gemini.video.gaze-timeout}")
    private Duration gazeTimeout;

    @Trace(
            operationName = "video.report",
            resourceName = "video.report.gaze"
    )
    public List<Integer> analyze(List<PreparedVideo> videos) {
        // 01. 내용 담기 | 답변 영상과 시선 분석 규칙
        Content content = toContent(videos);
        Content systemInstruction = Content.fromParts(
                Part.fromText(gazePrompt.system())
        );

        // 02. 응답 설정 | 제한 시간과 JSON 형식 지정
        GenerateContentConfig config = GenerateContentConfig.builder()
                .httpOptions(HttpOptions.builder()
                        .timeout(Math.toIntExact(gazeTimeout.toMillis()))
                        .build())
                .systemInstruction(systemInstruction)
                .responseMimeType("application/json")
                .responseJsonSchema(gazePrompt.schema())
                .build();

        // 03. 시선 분석 요청 | 모든 영상을 한 번에 분석
        GenerateContentResponse response = videoClient.models.generateContent(
                model,
                content,
                config
        );

        return gazeParser.parse(response.text());
    }

    private Content toContent(List<PreparedVideo> videos) {
        Part[] parts = videos.stream()
                .map(video -> Part.fromUri(video.uri(), video.mimeType()))
                .toArray(Part[]::new);

        return Content.fromParts(parts);
    }
}
