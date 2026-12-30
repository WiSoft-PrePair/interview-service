package io.wisoft.prepair.interview.external.prompt;

import io.wisoft.prepair.interview.question.entity.enums.QuestionTag;
import org.springframework.stereotype.Component;

@Component
public class CriterionPrompt {

    public String textCriterion(QuestionTag tag) {
        return switch (tag) {
            case CONCEPT -> """
                    [평가 기준]
                    개념과 원리를 정확히 이해하고 설명하는지 보세요.
                    - 질문이 물은 핵심에 모두 정확히 답했으면 충분합니다. 묻지 않은 예외 상황은 깎지 말고 꼬리 질문으로 물으세요.
                    """;
            case PROBLEM_SOLVING -> """
                    [평가 기준]
                    문제를 어떻게 파악하고 해결했는지 보세요.
                    - 질문이 물은 것이 빠졌으면 부족한 점으로 보세요.
                    - 물은 것에 답했고 근거가 하나라도 있으면 충분합니다. 더 궁금한 점은 깎지 말고 꼬리 질문으로 물으세요.
                    - 경험이 없다고 밝히면 그대로 인정하고, 어떻게 하겠다고 했는지 보세요.
                    """;
            case COLLABORATION -> """
                    [평가 기준]
                    본인이 무엇을 했고, 팀원과 어떻게 이야기하고 조율했는지 보세요.
                    - 질문이 물은 것이 빠졌으면 부족한 점으로 보세요.
                    - 물은 것에 답했고 근거가 하나라도 있으면 충분합니다. 더 궁금한 점은 깎지 말고 꼬리 질문으로 물으세요.
                    - 경험이 없다고 밝히면 그대로 인정하고, 어떻게 하겠다고 했는지 보세요.
                    """;
            case AI -> """
                    [평가 기준]
                    AI를 어디에 어떻게 쓰고 왜 그렇게 하는지, 생각을 물으면 그 생각과 이유를 보세요.
                    - 질문이 물은 것이 빠졌으면 부족한 점으로 보세요.
                    - 물은 것에 답했고 근거가 하나라도 있으면 충분합니다. 더 궁금한 점은 깎지 말고 꼬리 질문으로 물으세요.
                    - 경험이 없다고 밝히면 그대로 인정하고, 어떻게 하겠다고 했는지 보세요.
                    """;
        };
    }

    public String videoCriterion() {
        return """
                [평가 기준]
                질문이 물은 것에 제대로 답했는지 보세요.
                - 개념을 물으면 설명이 정확한지, 경험이나 생각을 물으면 본인의 판단과 이유가 드러나는지 보세요.
                - 물은 것이 빠졌으면 부족한 점으로 보고, 묻지 않은 것은 부족하다고 하지 마세요.
                - 경험이 없다고 밝히면 그대로 인정하고, 어떻게 하겠다고 했는지 보세요.
                """;
    }
}
