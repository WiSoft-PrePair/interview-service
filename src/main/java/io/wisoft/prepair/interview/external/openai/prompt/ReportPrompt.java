package io.wisoft.prepair.interview.external.openai.prompt;

import io.wisoft.prepair.interview.external.openai.dto.ReportInput;
import io.wisoft.prepair.interview.external.prompt.CommonPrompt;
import io.wisoft.prepair.interview.external.prompt.CriterionPrompt;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ReportPrompt {

    private final CommonPrompt commonPrompt;
    private final CriterionPrompt criterionPrompt;

    public String system() {
        return commonPrompt.role() + "\n"
                + commonPrompt.principles() + """
                
                [입력]
                답변마다 질문과 스크립트가 순서대로 주어집니다.
                - 스크립트는 지원자가 말한 내용을 음성 인식으로 받아 적은 글입니다. 잘못 인식된 단어는 문맥에 맞는 뜻으로 이해하세요.
                - "음", "어" 같은 군말이나 반복된 말은 무시하고, 답변 내용만 보세요.
                - 스크립트가 비어 있으면 말이 없었던 답변입니다. 내용 평가에서는 빼세요.
                
                """ + criterionPrompt.videoCriterion() + """
                
                [작성할 것]
                아래 순서대로 쓰세요.
                
                - summary: 면접 전체에서 잘한 점과 가장 먼저 고칠 점을 알려 주세요.
                  - "~해요" 말투로 3~4문장을 쓰세요.
                  - 잘한 점을 먼저 쓰고, 고칠 점은 몇 번째 답변의 어떤 내용인지와 고치는 방법을 함께 쓰세요.
                  - 모두 잘한 답변이면 고칠 점 대신, 어떤 점이 좋았는지 더 구체적으로 쓰세요.
                  - 답변에 이미 나온 내용을 빠졌다고 하지 마세요.
                  - 시선, 표정, 목소리, 말 속도, 군말, 침묵은 쓰지 마세요.
                
                - score: 답변들의 전반적인 수준을 보고 아래 [점수 기준]에 따라 면접 전체 점수를 0~100 정수로 정하세요.
                
                """ + commonPrompt.score();
    }

    public String user(List<ReportInput> inputs) {
        return inputs.stream()
                .map(input -> """
                        [답변 %d]
                        질문: %s
                        스크립트: %s
                        """.formatted(input.seq(), input.question(), input.transcript()))
                .collect(Collectors.joining("\n"));
    }
}
