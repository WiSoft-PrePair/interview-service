package io.wisoft.prepair.interview.external.openai.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.util.List;

@JsonPropertyOrder({"summary", "comments", "guide", "followUps", "score"})
public record GeneratedFeedback(
        String summary,
        List<Comment> comments,
        String guide,
        List<String> followUps,
        Integer score
) {
}
