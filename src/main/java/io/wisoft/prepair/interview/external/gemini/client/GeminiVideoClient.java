package io.wisoft.prepair.interview.external.gemini.client;

import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;
import io.wisoft.prepair.interview.external.gemini.dto.GeneratedVideoReport;
import io.wisoft.prepair.interview.external.gemini.dto.VideoAnalysisInput;
import io.wisoft.prepair.interview.external.gemini.prompt.VideoAnalysisPrompt;
import io.wisoft.prepair.interview.external.gemini.support.VideoAnalysisParser;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GeminiVideoClient {

    private final Client client;
    private final VideoAnalysisPrompt videoAnalysisPrompt;
    private final VideoAnalysisParser videoAnalysisParser;

    @Value("${external.gemini.video.model}")
    private String model;

    public GeneratedVideoReport generate(List<VideoAnalysisInput> inputs) {
        List<Part> parts = new ArrayList<>();

        for (int i = 0; i < inputs.size(); i++) {
            VideoAnalysisInput input = inputs.get(i);

            parts.add(Part.fromUri(input.video().uri(), input.video().mimeType()));
            parts.add(Part.fromText(videoAnalysisPrompt.answer(i + 1, input)));
        }

        GenerateContentConfig config = GenerateContentConfig.builder()
                .systemInstruction(Content.fromParts(Part.fromText(videoAnalysisPrompt.system())))
                .responseMimeType("application/json")
                .responseJsonSchema(videoAnalysisPrompt.schema())
                .build();

        GenerateContentResponse response = client.models.generateContent(
                model, Content.fromParts(parts.toArray(Part[]::new)), config
        );

        return videoAnalysisParser.parse(response.text());
    }
}
