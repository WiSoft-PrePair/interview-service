package io.wisoft.prepair.interview.question.dto;

import io.wisoft.prepair.interview.question.entity.enums.Job;
import io.wisoft.prepair.interview.question.entity.enums.PoolQuestionStatus;
import io.wisoft.prepair.interview.question.entity.enums.QuestionTag;

public record PoolQuestionCount(
        Job job,
        QuestionTag tag,
        PoolQuestionStatus status,
        long count
) {
}
