package io.wisoft.prepair.interview.answer.dto.response;


public sealed interface FeedbackEvent {

    record Chunk(String text) implements FeedbackEvent {
    }

    record Done(AnswerDetail answer) implements FeedbackEvent {
    }
}
