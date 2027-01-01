package io.wisoft.prepair.interview.question.service;

import io.wisoft.prepair.interview.common.exception.BusinessException;
import io.wisoft.prepair.interview.common.exception.ErrorCode;
import io.wisoft.prepair.interview.question.entity.Question;
import io.wisoft.prepair.interview.question.entity.PoolQuestion;
import io.wisoft.prepair.interview.question.entity.enums.QuestionStatus;
import io.wisoft.prepair.interview.question.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Component
@Transactional
@RequiredArgsConstructor
public class QuestionWriter {

    private final QuestionRepository questionRepository;

    // 충돌 처리 | 동시 요청이 같은 순번·풀 질문이면 유니크 제약에 걸려 409
    public Question save(UUID memberId, PoolQuestion poolQuestion, LocalDate assignedDate, int dailySeq) {
        try {
            return questionRepository.saveAndFlush(
                    new Question(memberId, poolQuestion, assignedDate, dailySeq)
            );
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException(ErrorCode.QUESTION_ASSIGN_CONFLICT, e);
        }
    }

    public void markAnswered(UUID questionId) {
        questionRepository.markAnswered(
                questionId, QuestionStatus.ANSWERED, Instant.now()
        );
    }
}
