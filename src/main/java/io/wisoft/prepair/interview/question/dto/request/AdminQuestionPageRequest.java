package io.wisoft.prepair.interview.question.dto.request;

import io.wisoft.prepair.interview.question.entity.enums.Job;
import io.wisoft.prepair.interview.question.entity.enums.PoolQuestionStatus;
import io.wisoft.prepair.interview.question.entity.enums.QuestionTag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Sort;

public record AdminQuestionPageRequest(
        Job job,

        QuestionTag tag,

        PoolQuestionStatus status,

        @Size(max = 50, message = "검색어는 50자 이하여야 합니다.")
        String keyword,

        @Min(value = 1, message = "페이지는 1 이상이어야 합니다.")
        Integer page,

        @Min(value = 1, message = "페이지 크기는 1 이상이어야 합니다.")
        @Max(value = 20, message = "페이지 크기는 20 이하여야 합니다.")
        Integer size,

        Sort.Direction direction
) {
    public AdminQuestionPageRequest {
        page = page == null
                ? 1
                : page;

        size = size == null
                ? 10
                : size;

        direction = direction == null
                ? Sort.Direction.DESC
                : direction;
    }
}
