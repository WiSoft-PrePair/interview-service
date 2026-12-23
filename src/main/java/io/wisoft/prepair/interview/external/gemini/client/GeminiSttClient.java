package io.wisoft.prepair.interview.external.gemini.client;

import com.google.genai.Client;
import com.google.genai.gaos.models.interactions.*;
import com.google.genai.gaos.models.operations.CreateInteractionRequestBody;
import datadog.trace.api.Trace;
import io.wisoft.prepair.interview.common.exception.BusinessException;
import io.wisoft.prepair.interview.common.exception.ErrorCode;
import io.wisoft.prepair.interview.external.gemini.dto.GeneratedTranscript;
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

    private final Client sttClient;
    private final SttParser sttParser;

    @Value("${external.gemini.stt.model}")
    private String model;

    @Trace(
            operationName = "video.answer",
            resourceName = "video.answer.stt"
    )
    public GeneratedTranscript transcribe(MediaFile audio) {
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

        Interaction interaction = sttClient.interactions
                .create(CreateInteractionRequestBody.of(request))
                .interaction()
                .orElseThrow(() -> new BusinessException(ErrorCode.GEMINI_INVALID_RESPONSE));

        return sttParser.parse(interaction);
    }
}

