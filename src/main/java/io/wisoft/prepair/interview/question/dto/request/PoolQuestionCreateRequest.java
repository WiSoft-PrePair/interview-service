package io.wisoft.prepair.interview.question.dto.request;

import io.wisoft.prepair.interview.question.entity.enums.Job;
import io.wisoft.prepair.interview.question.entity.enums.QuestionTag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PoolQuestionCreateRequest(
        @NotNull(message = "직무를 선택해 주세요.")
        Job job,

        @NotNull(message = "분류를 선택해 주세요.")
        QuestionTag tag,

        @NotBlank(message = "질문을 입력해 주세요.")
        @Size(max = 300, message = "질문은 300자 이하여야 합니다.")
        String question
) {
    public PoolQuestionCreateRequest {
        question = question == null
                ? null
                : question.strip();
    }
}
