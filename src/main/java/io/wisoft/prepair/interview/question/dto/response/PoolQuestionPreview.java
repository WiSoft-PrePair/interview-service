package io.wisoft.prepair.interview.question.dto.response;

import io.wisoft.prepair.interview.question.entity.PoolQuestion;
import io.wisoft.prepair.interview.question.entity.enums.Job;
import io.wisoft.prepair.interview.question.entity.enums.PoolQuestionStatus;
import io.wisoft.prepair.interview.question.entity.enums.QuestionTag;

import java.time.Instant;
import java.util.UUID;

public record PoolQuestionPreview(
        UUID id,
        Job job,
        QuestionTag tag,
        String question,
        PoolQuestionStatus status,
        Instant createdAt
) {
    public static PoolQuestionPreview from(PoolQuestion question) {
        return new PoolQuestionPreview(
                question.getId(),
                question.getJob(),
                question.getQuestionTag(),
                question.getQuestion(),
                question.getStatus(),
                question.getCreatedAt()
        );
    }
}
