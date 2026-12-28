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
        // 01. 음성 담기 | 음성 파일을 Base64로 바꿔 요청에 포함
        AudioContent content = AudioContent.builder()
                .data(Base64.getEncoder().encodeToString(audio.bytes()))
                .mimeType(AudioContentMimeType.of(audio.type()))
                .build();

        // 02. 변환 설정 | 한국어, 말한 그대로, 단어별 시각 포함
        TranscriptionConfig config = TranscriptionConfig.builder()
                .languageCodes(List.of(LANGUAGE))
                .mode(TranscriptionConfigMode.of(
                        VerbatimTranscriptionMode.builder()
                                .timestampGranularities(List.of("word"))
                                .build()))
                .build();

        // 03. 요청 구성 | 모델·음성·설정을 하나로 묶고 기록 저장은 끔
        CreateModelInteraction request = CreateModelInteraction.builder()
                .model(model)
                .input(InteractionsInput.of(content))
                .generationConfig(GenerationConfig.builder().transcriptionConfig(config).build())
                .store(false)
                .build();

        // 04. STT 호출 | Gemini에 보내고 응답이 비어 있으면 예외
        Interaction interaction = sttClient.interactions
                .create(CreateInteractionRequestBody.of(request))
                .interaction()
                .orElseThrow(() -> new BusinessException(ErrorCode.GEMINI_INVALID_RESPONSE));

        // 05. 결과 변환 | 응답에서 스크립트와 단어별 시각 추출
        return sttParser.parse(interaction);
    }
}

