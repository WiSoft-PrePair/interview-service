package io.wisoft.prepair.interview.external.openai.dto;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({"phrase", "content"})
public record Comment(
        @JsonPropertyDescription("답변 원문과 글자가 완전히 같은 구절. 오타, 띄어쓰기, 문장부호도 고치지 않는다")
        String phrase,

        String content
) {
}
