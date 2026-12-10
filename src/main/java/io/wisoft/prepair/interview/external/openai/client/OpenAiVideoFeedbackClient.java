package io.wisoft.prepair.interview.external.openai.client;

import io.wisoft.prepair.interview.external.openai.dto.GeneratedVideoFeedback;
import io.wisoft.prepair.interview.external.openai.prompt.VideoFeedbackPrompt;
import io.wisoft.prepair.interview.external.openai.support.CallType;
import io.wisoft.prepair.interview.external.openai.support.OpenAiChat;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OpenAiVideoFeedbackClient {

    private final OpenAiChat openAiChat;
    private final VideoFeedbackPrompt videoFeedbackPrompt;

    public GeneratedVideoFeedback generate(String question, String transcript) {
        return openAiChat.call(
                CallType.VIDEO_FEEDBACK,
                videoFeedbackPrompt.system(),
                videoFeedbackPrompt.user(question, transcript),
                new ParameterizedTypeReference<>() {
                });
    }
}
