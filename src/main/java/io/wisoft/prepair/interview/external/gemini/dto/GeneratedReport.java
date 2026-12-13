package io.wisoft.prepair.interview.external.gemini.dto;

import java.util.List;

public record GeneratedReport(
        List<Integer> gaze,
        int score,
        String summary
) {
}
