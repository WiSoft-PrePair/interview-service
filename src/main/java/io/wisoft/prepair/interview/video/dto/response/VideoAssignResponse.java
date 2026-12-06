package io.wisoft.prepair.interview.video.dto.response;

import io.wisoft.prepair.interview.video.entity.VideoSession;

import java.util.List;
import java.util.UUID;

public record VideoAssignResponse(
        UUID sessionId,
        List<VideoQuestionInfo> questions
) {
    public static VideoAssignResponse of(VideoSession session, List<VideoQuestionInfo> questions) {
        return new VideoAssignResponse(session.getId(), questions);
    }
}
