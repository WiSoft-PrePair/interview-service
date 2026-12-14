package io.wisoft.prepair.interview.video.dto.response;

public record VideoQuotaResponse(
        int used,
        int limit,
        int remaining
) {
    public static VideoQuotaResponse of(int used, int limit, int remaining) {
        return new VideoQuotaResponse(
                used,
                limit,
                remaining
        );
    }
}
