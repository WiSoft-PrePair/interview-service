package io.wisoft.prepair.interview.video.dto.response;


import io.wisoft.prepair.interview.video.entity.VideoQuestion;

public record VideoQuestionInfo(
        int seq,
        String question,
        String audioUrl
) {
    public static VideoQuestionInfo of(VideoQuestion question, String audioUrl) {
        return new VideoQuestionInfo(question.getSeq(), question.getQuestion(), audioUrl);
    }
}
