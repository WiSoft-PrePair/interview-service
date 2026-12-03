package io.wisoft.prepair.interview.answer.dto.response;

import io.wisoft.prepair.interview.common.exception.ErrorCode;

public sealed interface FeedbackEvent {

    record Chunk(String text) implements FeedbackEvent {
    }

    record Done(AnswerDetail answer) implements FeedbackEvent {
    }
}
