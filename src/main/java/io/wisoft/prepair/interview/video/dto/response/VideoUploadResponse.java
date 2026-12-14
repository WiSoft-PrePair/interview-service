package io.wisoft.prepair.interview.video.dto.response;

public record VideoUploadResponse(
        String audioUrl,
        String videoUrl
) {
    public static VideoUploadResponse of(String audioUrl, String videoUrl) {
        return new VideoUploadResponse(
                audioUrl,
                videoUrl
        );
    }
}
