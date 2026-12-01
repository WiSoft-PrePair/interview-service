package io.wisoft.prepair.interview.answer.dto.response;

import io.wisoft.prepair.interview.answer.entity.Answer;
import io.wisoft.prepair.interview.answer.entity.Feedback;

import java.time.Instant;
import java.util.UUID;

public record AnswerDetail(
        UUID id,
        String answer,
        Feedback feedback,
        Instant createdAt
) {
    public static AnswerDetail from(Answer answer) {
        return new AnswerDetail(
                answer.getId(),
                answer.getAnswer(),
                answer.getFeedback(),
                answer.getCreatedAt()
        );
    }
}
