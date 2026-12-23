package io.wisoft.prepair.interview.external.openai.client;

import datadog.trace.api.Trace;
import io.wisoft.prepair.interview.external.openai.dto.GeneratedFillers;
import io.wisoft.prepair.interview.external.openai.prompt.FillerPrompt;
import io.wisoft.prepair.interview.external.openai.support.CallType;
import io.wisoft.prepair.interview.external.openai.support.OpenAiChat;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class OpenAiFillerClient {

    private final OpenAiChat openAiChat;
    private final FillerPrompt fillerPrompt;

    @Trace(
            operationName = "video.answer",
            resourceName = "video.answer.filler"
    )
    public List<Integer> generate(List<String> words) {
        GeneratedFillers fillers = openAiChat.call(
                CallType.FILLER,
                fillerPrompt.system(),
                fillerPrompt.user(words),
                new ParameterizedTypeReference<>() {
                });

        return fillers.indexes().stream()
                .filter(index -> index != null && index >= 0 && index < words.size())
                .distinct()
                .toList();
    }
}

