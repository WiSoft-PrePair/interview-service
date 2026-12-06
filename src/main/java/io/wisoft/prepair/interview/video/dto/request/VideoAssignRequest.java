package io.wisoft.prepair.interview.video.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record VideoAssignRequest(
        @Positive(message = "올바른 질문 세트를 선택해 주세요.")
        @NotNull(message = "질문 세트를 선택해 주세요.")
        Integer setNo
) {
}
