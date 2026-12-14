package io.wisoft.prepair.interview.video.dto.response;

import io.wisoft.prepair.interview.video.entity.VideoSession;
import io.wisoft.prepair.interview.video.entity.enums.VideoReportStatus;
import io.wisoft.prepair.interview.video.entity.enums.VideoSessionStatus;

import java.time.LocalDate;
import java.util.UUID;

public record VideoSessionPreview(
        UUID id,
        int setNo,
        String question,
        LocalDate assignedDate,
        VideoSessionStatus sessionStatus,
        VideoReportStatus reportStatus
) {
    public static VideoSessionPreview of(VideoSession session, String question) {
        return new VideoSessionPreview(
                session.getId(),
                session.getSetNo(),
                question,
                session.getAssignedDate(),
                session.getSessionStatus(),
                session.getReportStatus()
        );
    }
}
