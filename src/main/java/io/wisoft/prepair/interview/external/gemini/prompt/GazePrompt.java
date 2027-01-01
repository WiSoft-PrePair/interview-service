package io.wisoft.prepair.interview.external.gemini.prompt;

import io.wisoft.prepair.interview.external.gemini.dto.GeneratedGaze;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class GazePrompt {

    private final BeanOutputConverter<GeneratedGaze> converter = new BeanOutputConverter<>(GeneratedGaze.class);

    public String system() {
        return """
                [역할]
                면접 답변 영상을 보고 지원자의 시선을 분석합니다.
                
                [입력]
                지원자의 답변 영상이 순서대로 주어집니다.
                
                [작성할 것]
                - gaze: 먼저 영상마다 지원자의 얼굴이 보이는지 확인하세요.
                  - 얼굴이 보이는 영상이 하나도 없으면 빈 배열([])로 쓰세요.
                  - 얼굴이 보이는 영상이 있으면, 그 영상에서만 지원자가 어디를 봤는지 비율(%)로 쓰세요.
                  - 왼쪽 위, 위, 오른쪽 위, 왼쪽, 정면, 오른쪽, 왼쪽 아래, 아래, 오른쪽 아래 순서로 9개를 쓰세요. 정면은 카메라를 보는 것입니다.
                  - 값은 0 이상의 정수이고, 합은 100이어야 합니다.
                """;
    }

    public Map<String, Object> schema() {
        return converter.getJsonSchemaMap();
    }
}
