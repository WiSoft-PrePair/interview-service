package io.wisoft.prepair.interview.video.dto.request;

import jakarta.validation.constraints.NotBlank;

public record VideoUploadRequest(
        @NotBlank(message = "영상 형식을 알려 주세요.")
        String contentType
) {
}
