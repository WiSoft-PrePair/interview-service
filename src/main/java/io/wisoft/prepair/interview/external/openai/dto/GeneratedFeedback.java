package io.wisoft.prepair.interview.external.openai.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.util.List;

@JsonPropertyOrder({"comments", "summary", "guide", "followUps"})
public record GeneratedFeedback(
        List<Comment> comments,
        String summary,
        String guide,
        List<String> followUps
) {
}
