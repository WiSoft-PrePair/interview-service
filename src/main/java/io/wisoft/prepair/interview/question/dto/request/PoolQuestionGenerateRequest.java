package io.wisoft.prepair.interview.question.dto.request;

import io.wisoft.prepair.interview.question.entity.enums.Job;
import io.wisoft.prepair.interview.question.entity.enums.QuestionTag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record PoolQuestionGenerateRequest(
        @NotEmpty(message = "직무를 선택해 주세요.")
        Set<@NotNull(message = "직무가 비어 있습니다.") Job> jobs,

        @NotEmpty(message = "분류를 선택해 주세요.")
        Set<@NotNull(message = "분류가 비어 있습니다.") QuestionTag> tags,

        @NotNull(message = "분류별 개수를 입력해 주세요.")
        @Min(value = 1, message = "분류별 개수는 1 이상이어야 합니다.")
        @Max(value = 50, message = "분류별 개수는 50 이하여야 합니다.")
        Integer countPerTag
) {
}
