package io.wisoft.prepair.interview.video.entity.vo;

import java.util.List;

public record Pace(
        int average,
        List<Integer> points,
        List<AnswerStart> answerStarts
) {

    public record AnswerStart(
            int seq,
            int start
    ) {
    }
}
