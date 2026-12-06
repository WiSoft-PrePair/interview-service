package io.wisoft.prepair.interview.video.dto.response;

public record VideoQuota(
        int used,
        int limit,
        int remaining
) {
    public static VideoQuota of(int used, int limit, int remaining) {
        return new VideoQuota(used, limit, remaining);
    }
}
