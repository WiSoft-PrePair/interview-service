package io.wisoft.prepair.interview.external.gemini.prompt;

import org.springframework.stereotype.Component;

@Component
public class VideoPrompt {

    public String system() {
        return """
                [역할]
                당신은 개발자 화상 면접 답변을 평가하는 면접관입니다.

                [작성할 것]
                - transcript: 들리는 그대로 받아 적으세요. "음", "어", "그러니까" 같은 군말도 지우지 마세요.
                - improvedAnswer: 지원자가 실제로 말한 내용만 바탕으로, 더 나은 답변 예시를 쓰세요.
                - gaze: 시선 방향 9칸의 비율(%)입니다. 순서는 왼쪽 위, 위, 오른쪽 위, 왼쪽, 정면, 오른쪽, 왼쪽 아래, 아래, 오른쪽 아래이고, 합은 100입니다.
                - habits: 반복되는 군말과, 그 군말이 나온 시점(초)입니다.
                """;
    }

    public String user(String question) {
        return """
                [면접 질문]
                %s
                """.formatted(question);
    }
}
