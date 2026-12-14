package io.wisoft.prepair.interview.video.dto.response;

import io.wisoft.prepair.interview.video.entity.VideoSession;
import io.wisoft.prepair.interview.video.entity.VideoQuestion;

import java.util.List;
import java.util.UUID;

public record VideoAssignResponse(
        UUID sessionId,
        List<AssignedQuestion> questions
) {
    public static VideoAssignResponse of(VideoSession session, List<AssignedQuestion> questions) {
        return new VideoAssignResponse(session.getId(), questions);
    }

    public record AssignedQuestion(
            int seq,
            String question,
            String audioUrl
    ) {
        public static AssignedQuestion of(VideoQuestion question, String audioUrl) {
            return new AssignedQuestion(
                    question.getSeq(),
                    question.getQuestion(),
                    audioUrl
            );
        }
    }
}
