package io.wisoft.prepair.interview.video.dto.response;

import io.wisoft.prepair.interview.video.entity.VideoAnswer;
import io.wisoft.prepair.interview.video.entity.VideoQuestion;
import io.wisoft.prepair.interview.video.entity.enums.VideoAnswerStatus;
import io.wisoft.prepair.interview.video.entity.vo.Filler;
import io.wisoft.prepair.interview.video.entity.vo.Pace;
import io.wisoft.prepair.interview.video.entity.vo.SessionReport;

import java.util.List;

public record VideoReportResponse(
        Integer score,
        Integer duration,
        Pace pace,
        List<Integer> gaze,
        List<Filler> fillers,
        String summary,
        List<ReviewedQuestion> answers
) {
    public static VideoReportResponse of(SessionReport report, List<ReviewedQuestion> answers) {
        return new VideoReportResponse(
                report.score(),
                report.duration(),
                report.pace(),
                report.gaze(),
                report.fillers(),
                report.summary(),
                answers
        );
    }

    public record ReviewedQuestion(
            int seq,
            String question,
            String transcript,
            String improvedAnswer,
            VideoAnswerStatus status
    ) {
        public static ReviewedQuestion of(VideoQuestion question, VideoAnswer answer) {
            if (answer == null) {
                return new ReviewedQuestion(
                        question.getSeq(),
                        question.getQuestion(),
                        null,
                        null,
                        null
                );
            }

            return new ReviewedQuestion(
                    question.getSeq(),
                    question.getQuestion(),
                    answer.getReview() == null ? null : answer.getReview().transcript(),
                    answer.getReview() == null ? null : answer.getReview().improvedAnswer(),
                    answer.getAnswerStatus()
            );
        }
    }
}
