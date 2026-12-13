package io.wisoft.prepair.interview.video.dto.response;

import io.wisoft.prepair.interview.video.entity.VideoAnswer;

public record ReviewedAnswer(
        int seq,
        String question,
        String transcript,
        String improvedAnswer
) {
    public static ReviewedAnswer of(VideoAnswer answer, String question) {
        return new ReviewedAnswer(
                answer.getSeq(),
                question,
                answer.getReview().transcript(),
                answer.getReview().improvedAnswer()
        );
    }
}
