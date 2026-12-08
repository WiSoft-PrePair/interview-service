package io.wisoft.prepair.interview.video.dto.response;

public record VideoUploadResponse(
        String uploadUrl
) {
    public static VideoUploadResponse of(String uploadUrl) {
        return new VideoUploadResponse(uploadUrl);
    }
}
