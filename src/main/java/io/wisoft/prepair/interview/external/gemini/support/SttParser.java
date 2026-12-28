package io.wisoft.prepair.interview.external.gemini.support;

import com.google.genai.gaos.models.interactions.*;
import io.wisoft.prepair.interview.common.exception.BusinessException;
import io.wisoft.prepair.interview.common.exception.ErrorCode;
import io.wisoft.prepair.interview.external.gemini.dto.GeneratedTranscript;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class SttParser {

    public GeneratedTranscript parse(Interaction interaction) {
        // 01. 변환 | 스크립트, 단어별 시각을 꺼냄
        String transcript = interaction.outputText().orElse("").strip();
        List<GeneratedTranscript.Word> words = toWords(interaction);

        // 02. 검증 | 처리가 안 끝났거나, 스크립트는 있는데 단어별 시각이 없으면 실패
        validate(interaction, transcript, words);

        return new GeneratedTranscript(transcript, words);
    }

    private void validate(Interaction interaction, String transcript, List<GeneratedTranscript.Word> words) {
        InteractionStatus status = interaction.status().orElse(null);

        boolean invalid = !InteractionStatus.COMPLETED.equals(status)
                || (StringUtils.hasText(transcript) && words.isEmpty());

        if (invalid) {
            log.atWarn()
                    .addKeyValue("sttStatus", status)
                    .addKeyValue("words", words.size())
                    .log("[Gemini] STT 검증 실패 | 처리 미완료 또는 단어별 시각 누락");
            throw new BusinessException(ErrorCode.GEMINI_INVALID_RESPONSE);
        }
    }

    private List<GeneratedTranscript.Word> toWords(Interaction interaction) {
        List<Step> steps = interaction.steps().orElse(List.of());
        if (steps.isEmpty()) {
            return List.of();
        }

        ModelOutputStep output = (ModelOutputStep) steps.get(0);
        TextContent textContent = (TextContent) output.content().orElseThrow().get(0);

        List<GeneratedTranscript.Word> words = new ArrayList<>();
        for (Annotation annotation : textContent.annotations().orElse(List.of())) {
            if (annotation instanceof WordInfo info) {
                words.add(GeneratedTranscript.Word.from(info));
            }
        }

        return words;
    }
}
