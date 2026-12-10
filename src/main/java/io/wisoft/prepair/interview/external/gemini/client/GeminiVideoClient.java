package io.wisoft.prepair.interview.external.gemini.client;

import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.Part;
import io.wisoft.prepair.interview.external.gemini.dto.GeneratedVideoFeedback;
import io.wisoft.prepair.interview.external.gemini.prompt.VideoPrompt;
import io.wisoft.prepair.interview.external.gemini.support.VideoFeedbackParser;
import io.wisoft.prepair.interview.external.storage.VideoFile;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GeminiVideoClient {

    private final VideoFeedbackParser feedbackParser;
    private final VideoPrompt videoPrompt;
    private final Client client;

    @Value("${external.gemini.model}")
    private String model;

    public GeneratedVideoFeedback generate(VideoFile video, String question) {
        Content content = Content.fromParts(
                Part.fromBytes(video.bytes(), video.type()),
                Part.fromText(videoPrompt.user(question))
        );

        GenerateContentConfig config = GenerateContentConfig.builder()
                .systemInstruction(Content.fromParts(Part.fromText(videoPrompt.system())))
                .responseMimeType("application/json")
                .responseJsonSchema(feedbackParser.schema())
                .build();

        String json = client.models.generateContent(model, content, config).text();
        return feedbackParser.parse(json);
    }
}
