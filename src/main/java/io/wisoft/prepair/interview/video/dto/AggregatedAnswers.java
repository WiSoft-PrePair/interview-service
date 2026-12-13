package io.wisoft.prepair.interview.video.dto;

import io.wisoft.prepair.interview.video.entity.vo.Filler;
import io.wisoft.prepair.interview.video.entity.vo.Pace;

import java.util.List;

public record AggregatedAnswers(
        int duration,
        Pace pace,
        List<Filler> fillers
) {
}
