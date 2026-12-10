package io.wisoft.prepair.interview.external.gemini.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.util.List;

@JsonPropertyOrder({"label", "times"})
public record Habit(
        String label,
        List<Integer> times
) {
}
