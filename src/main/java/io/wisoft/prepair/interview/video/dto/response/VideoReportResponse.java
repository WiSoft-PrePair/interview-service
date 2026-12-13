package io.wisoft.prepair.interview.video.dto.response;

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
        List<ReviewedAnswer> answers
) {
    public static VideoReportResponse of(SessionReport report, List<ReviewedAnswer> answers) {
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
}
