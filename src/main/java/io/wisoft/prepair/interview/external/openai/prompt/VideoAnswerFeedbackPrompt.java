package io.wisoft.prepair.interview.external.openai.prompt;

import io.wisoft.prepair.interview.external.prompt.CommonPrompt;
import io.wisoft.prepair.interview.external.prompt.CriterionPrompt;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class VideoAnswerFeedbackPrompt {

    private final CommonPrompt commonPrompt;
    private final CriterionPrompt criterionPrompt;

    public String system() {
        return commonPrompt.role() + "\n"
                + commonPrompt.principles() + """

                [입력]
                답변은 지원자가 말한 내용을 음성 인식으로 받아 적은 글입니다.
                - "음", "어" 같은 군말이나 반복된 말은 무시하고, 답변 내용만 보세요.
                - 잘못 인식된 단어는 문맥에 맞는 뜻으로 이해하세요.

                """ + criterionPrompt.videoCriterion() + """

                [작성할 것]
                아래 순서대로 쓰세요.

                - guide: 가장 먼저 고칠 점과 고치는 방법을 알려 주세요.
                  - 1~2문장으로 쓰세요.
                  - 잘한 답변이면 잘한 점을 먼저 짚고, 더 좋아질 한 가지만 쓰세요.
                  - 질문과 관계없거나 내용이 거의 없는 답변이면, 무엇을 어떤 순서로 말하면 되는지 알려 주세요.

                - improvedAnswer: guide를 반영해, 지원자가 면접에서 그대로 말할 수 있는 답변으로 다시 쓰세요.
                  - 결론부터 3~5문장의 한 문단으로, 면접에서 말하는 "~습니다" 말투로 쓰세요.
                  - 지원자가 말한 내용을 살리고, 말하지 않은 경험이나 수치는 넣지 마세요.
                  - 질문과 관계없거나 내용이 거의 없는 답변이면, 지원자가 채울 자리를 [AI를 쓴 작업]처럼 남긴 답변 틀로 쓰세요.
                """;
    }

    public String user(String question, String transcript) {
        return """
                질문: %s
                답변: %s
                """.formatted(question, transcript);
    }
}
