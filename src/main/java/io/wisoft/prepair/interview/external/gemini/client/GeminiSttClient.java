package io.wisoft.prepair.interview.external.gemini.client;

import com.google.genai.Client;
import com.google.genai.gaos.models.interactions.*;
import com.google.genai.gaos.models.operations.CreateInteractionRequestBody;
import io.wisoft.prepair.interview.external.gemini.dto.SttTranscript;
import io.wisoft.prepair.interview.external.gemini.support.SttParser;
import io.wisoft.prepair.interview.external.storage.MediaFile;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Base64;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GeminiSttClient {

    private static final String LANGUAGE = "ko-KR";

    private final Client client;
    private final SttParser sttParser;

    @Value("${external.gemini.stt.model}")
    private String model;

    public SttTranscript transcribe(MediaFile audio) {
        AudioContent content = AudioContent.builder()
                .data(Base64.getEncoder().encodeToString(audio.bytes()))
                .mimeType(AudioContentMimeType.of(audio.type()))
                .build();

        TranscriptionConfig config = TranscriptionConfig.builder()
                .languageCodes(List.of(LANGUAGE))
                .mode(TranscriptionConfigMode.of(
                        VerbatimTranscriptionMode.builder()
                                .timestampGranularities(List.of("word"))
                                .build()))
                .build();

        CreateModelInteraction request = CreateModelInteraction.builder()
                .model(model)
                .input(InteractionsInput.of(content))
                .generationConfig(GenerationConfig.builder().transcriptionConfig(config).build())
                .build();

        Interaction interaction = client.interactions
                .create(CreateInteractionRequestBody.of(request))
                .interaction()
                .orElseThrow(() -> new IllegalStateException("STT 응답 없음"));

        return sttParser.parse(interaction);
    }
}

