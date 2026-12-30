package io.wisoft.prepair.interview.external.openai.client;

import io.wisoft.prepair.interview.external.openai.dto.GeneratedFeedback;
import io.wisoft.prepair.interview.external.openai.prompt.TextAnswerFeedbackPrompt;
import io.wisoft.prepair.interview.external.openai.support.CallType;
import io.wisoft.prepair.interview.external.openai.support.OpenAiChat;
import io.wisoft.prepair.interview.question.entity.enums.QuestionTag;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

@Component
@RequiredArgsConstructor
public class OpenAiTextFeedbackClient {

    private final OpenAiChat openAiChat;
    private final TextAnswerFeedbackPrompt textAnswerFeedbackPrompt;

    public Flux<String> generate(QuestionTag tag, String question, String answer) {
        return openAiChat.stream(
                CallType.FEEDBACK,
                textAnswerFeedbackPrompt.system(tag),
                textAnswerFeedbackPrompt.user(question, answer),
                GeneratedFeedback.class
        );
    }
}
