package io.wisoft.prepair.interview.video.dto.response;

import io.wisoft.prepair.interview.video.entity.VideoSession;
import io.wisoft.prepair.interview.video.entity.enums.VideoReportStatus;
import io.wisoft.prepair.interview.video.entity.enums.VideoSessionStatus;

import java.util.UUID;

public record VideoCloseResponse(
        UUID sessionId,
        VideoSessionStatus sessionStatus,
        VideoReportStatus reportStatus
) {
    public static VideoCloseResponse of(VideoSession session) {
        return new VideoCloseResponse(
                session.getId(),
                session.getSessionStatus(),
                session.getReportStatus()
        );
    }
}
