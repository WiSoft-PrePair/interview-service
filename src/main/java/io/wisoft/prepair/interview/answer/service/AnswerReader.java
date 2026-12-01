package io.wisoft.prepair.interview.answer.service;

import io.wisoft.prepair.interview.answer.entity.Answer;
import io.wisoft.prepair.interview.answer.repository.AnswerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AnswerReader {

    private final AnswerRepository answerRepository;

    public List<Answer> getAnswers(UUID questionId) {
        return answerRepository.findHistory(questionId);
    }
}
