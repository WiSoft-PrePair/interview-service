package io.wisoft.prepair.interview.external.openai.prompt;

import io.wisoft.prepair.interview.external.prompt.CommonPrompt;
import io.wisoft.prepair.interview.external.prompt.CriterionPrompt;
import io.wisoft.prepair.interview.question.entity.enums.QuestionTag;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TextAnswerFeedbackPrompt {

    private final CommonPrompt commonPrompt;
    private final CriterionPrompt criterionPrompt;

    public String system(QuestionTag tag) {
        return commonPrompt.role() + "\n"
                + commonPrompt.principles() + "\n"
                + criterionPrompt.textCriterion(tag) + """
                
                [작성할 것]
                아래 순서대로 쓰세요.
                
                - summary: 답변을 들으면서 어떤 점이 좋거나 아쉬웠는지 지원자에게 이야기하듯 쓰세요.
                  - 2~3문장의 한 문단으로 쓰고, 지원자가 한 말을 다시 요약하지 마세요.
                
                - comments: 평가에 영향이 큰 구절을 골라, 무엇이 좋거나 부족하고 면접관에게 어떻게 들렸는지 알려 주세요.
                  - 최대 3개, 짧은 답변은 최대 2개까지 고르세요. 없으면 빈 배열로 두세요.
                  - phrase: 고른 구절을 답변에 있는 그대로 옮기세요.
                  - content: "- "로 시작하는 1~2문장으로 쓰세요. 틀린 내용은 맞는 설명을 알려 주고, 좋기만 한 곳은 칭찬만 하세요.
                
                - guide: 지원자가 다음에 더 잘 답할 수 있도록 고칠 점과 그 이유를 알려 주세요.
                  - 최대 3개까지, 면접에서 말할 차례대로 쓰세요. 이미 잘한 답변이면 가장 도움이 될 한 가지만 쓰세요.
                  - 지원자가 이미 말한 내용을 또 말하라고 하지 마세요.
                  - 고칠 점마다 "- "로 시작하고, 다음 줄에 "예)"로 시작하는 예시를 지원자의 답변 말투로 쓰세요.
                  - 예시에 필요한 경험이나 수치가 답변에 없으면 지어내지 말고, 지원자가 채울 자리를 [맡은 역할], [개선된 수치]처럼 남겨 두세요.
                    이런 자리는 예시마다 최대 2개만 쓰세요.
                
                - followUps: 이 답변을 들은 면접관이 바로 이어서 물을 만한 꼬리 질문을 쓰세요.
                  - 1~2개를 쓰고, 질문 하나에는 한 가지만 물으세요.
                  - 답변에서 빠지거나 모호한 부분을 먼저 물으세요. 충분히 답했으면 그 선택의 이유나 예외 상황을 한 단계 더 깊이 물으세요.
                
                - score: [점수 기준]에 따라 답변을 종합 평가한 1~100 정수입니다.
                
                """ + commonPrompt.score();
    }

    public String user(String question, String answer) {
        return """
                질문: %s
                답변: %s
                """.formatted(question, answer);
    }
}
