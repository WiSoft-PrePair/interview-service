package io.wisoft.prepair.interview.external.gemini.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.util.List;

@JsonPropertyOrder({"transcript", "improvedAnswer", "gaze", "habits"})
public record GeneratedVideoFeedback(
        String transcript,
        String improvedAnswer,
        List<Integer> gaze,
        List<Habit> habits
) {
}
