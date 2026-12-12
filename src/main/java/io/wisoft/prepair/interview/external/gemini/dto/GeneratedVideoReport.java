package io.wisoft.prepair.interview.external.gemini.dto;

import java.util.List;

public record GeneratedVideoReport(
        List<Integer> gaze,
        String gazeComment,
        int score,
        String summary
) {
}
