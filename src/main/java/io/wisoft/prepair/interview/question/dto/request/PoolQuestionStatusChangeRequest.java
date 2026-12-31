package io.wisoft.prepair.interview.question.dto.request;

import io.wisoft.prepair.interview.question.entity.enums.PoolQuestionStatus;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record PoolQuestionStatusChangeRequest(
        @NotEmpty(message = "질문을 선택해 주세요.")
        List<@NotNull(message = "질문 ID가 비어 있습니다.") UUID> ids,

        @NotNull(message = "변경할 상태를 선택해 주세요.")
        PoolQuestionStatus status
) {
}
