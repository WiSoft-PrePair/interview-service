package io.wisoft.prepair.interview.external.gemini.support;

import com.google.genai.gaos.models.interactions.*;
import io.wisoft.prepair.interview.common.exception.BusinessException;
import io.wisoft.prepair.interview.common.exception.ErrorCode;
import io.wisoft.prepair.interview.external.gemini.dto.GeneratedTranscript;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Stream;

@Slf4j
@Component
public class SttParser {

    public GeneratedTranscript parse(Interaction interaction) {
        // 01. 변환 | 스크립트, 단어별 시각을 꺼냄
        String transcript = interaction.outputText().orElse(null);
        List<GeneratedTranscript.Word> words = findWords(interaction);

        // 02. 검증 | 처리가 안 끝났거나, 스크립트는 있는데 단어별 시각이 없으면 실패
        validate(interaction, transcript, words);

        // 03. 무음 확인 | 스크립트가 비었으면 말이 없었던 것
        if (!StringUtils.hasText(transcript)) {
            return new GeneratedTranscript("", List.of());
        }

        return new GeneratedTranscript(transcript.strip(), words);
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

    private List<GeneratedTranscript.Word> findWords(Interaction interaction) {
        return interaction.steps().orElse(List.of()).stream()
                .flatMap(step -> step instanceof ModelOutputStep output ? output.content().orElse(List.of()).stream() : Stream.empty())
                .flatMap(content -> content instanceof TextContent text ? text.annotations().orElse(List.of()).stream() : Stream.empty())
                .filter(WordInfo.class::isInstance)
                .map(annotation -> toWord((WordInfo) annotation))
                .toList();
    }

    private GeneratedTranscript.Word toWord(WordInfo info) {
        return new GeneratedTranscript.Word(
                info.text().orElse(""),
                toSeconds(info.startOffset().orElse("0s")),
                toSeconds(info.endOffset().orElse("0s"))
        );
    }

    private double toSeconds(String offset) {
        return Double.parseDouble(offset.substring(0, offset.length() - 1));
    }
}
