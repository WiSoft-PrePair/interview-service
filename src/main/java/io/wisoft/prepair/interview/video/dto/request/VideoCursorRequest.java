package io.wisoft.prepair.interview.video.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.Instant;

public record VideoCursorRequest(
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        Instant cursor,

        @Min(value = 1, message = "페이지 크기는 1 이상이어야 합니다.")
        @Max(value = 20, message = "페이지 크기는 20 이하여야 합니다.")
        Integer size,

        @Positive(message = "올바른 질문 세트를 선택해 주세요.")
        Integer setNo
) {
    public VideoCursorRequest {
        size = size == null ? 10 : size;
    }
}
