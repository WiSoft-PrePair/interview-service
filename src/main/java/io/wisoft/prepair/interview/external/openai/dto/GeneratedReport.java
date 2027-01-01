package io.wisoft.prepair.interview.external.openai.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({"summary", "score"})
public record GeneratedReport(
        String summary,
        int score
) {
}
