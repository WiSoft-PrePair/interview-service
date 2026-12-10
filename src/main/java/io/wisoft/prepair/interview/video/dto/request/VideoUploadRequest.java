package io.wisoft.prepair.interview.video.dto.request;

import jakarta.validation.constraints.NotBlank;

public record VideoUploadRequest(
        @NotBlank(message = "음성 형식을 알려 주세요.")
        String audioType,

        @NotBlank(message = "영상 형식을 알려 주세요.")
        String videoType
) {
}
