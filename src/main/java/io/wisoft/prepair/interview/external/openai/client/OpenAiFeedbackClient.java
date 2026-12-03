package io.wisoft.prepair.interview.external.openai.client;

import io.wisoft.prepair.interview.external.openai.dto.GeneratedFeedback;
import io.wisoft.prepair.interview.external.openai.prompt.FeedbackPrompt;
import io.wisoft.prepair.interview.external.openai.support.CallType;
import io.wisoft.prepair.interview.external.openai.support.OpenAiChat;
import io.wisoft.prepair.interview.question.entity.enums.QuestionTag;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

@Component
@RequiredArgsConstructor
public class OpenAiFeedbackClient {

    private final OpenAiChat openAiChat;
    private final FeedbackPrompt feedbackPrompt;

    public Flux<String> generate(QuestionTag tag, String question, String answer) {
        return openAiChat.stream(
                CallType.FEEDBACK,
                feedbackPrompt.system(),
                feedbackPrompt.user(tag, question, answer),
                GeneratedFeedback.class
        );
    }
}
