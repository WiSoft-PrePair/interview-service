package io.wisoft.prepair.interview.video.dto.response;

import io.wisoft.prepair.interview.video.entity.VideoAnswer;
import io.wisoft.prepair.interview.video.entity.enums.VideoAnswerStatus;

import java.util.UUID;

public record VideoAnswerResponse(
        UUID answerId,
        int seq,
        VideoAnswerStatus status
) {
    public static VideoAnswerResponse from(VideoAnswer answer) {
        return new VideoAnswerResponse(
                answer.getId(),
                answer.getSeq(),
                answer.getAnswerStatus()
        );
    }
}
