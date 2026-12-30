package io.wisoft.prepair.interview.external.gemini.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.util.List;

@JsonPropertyOrder({"gaze", "summary", "score"})
public record GeneratedReport(
        List<Integer> gaze,
        int score,
        String summary
) {
}
