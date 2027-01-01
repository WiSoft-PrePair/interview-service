package io.wisoft.prepair.interview.question.service.pool;

import io.wisoft.prepair.interview.common.exception.BusinessException;
import io.wisoft.prepair.interview.common.exception.ErrorCode;
import io.wisoft.prepair.interview.question.dto.PoolQuestionCount;
import io.wisoft.prepair.interview.question.dto.TagCount;
import io.wisoft.prepair.interview.question.entity.PoolQuestion;
import io.wisoft.prepair.interview.question.entity.enums.Job;
import io.wisoft.prepair.interview.question.entity.enums.PoolQuestionStatus;
import io.wisoft.prepair.interview.question.entity.enums.QuestionTag;
import io.wisoft.prepair.interview.question.repository.PoolQuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@RequiredArgsConstructor
public class QuestionPoolReader {

    private final PoolQuestionRepository poolRepository;

    public List<PoolQuestion> findSimilar(Job job, QuestionTag tag, float[] embedding, double minSimilarity, int candidateLimit) {
        return poolRepository.findSimilar(job, tag, embedding, minSimilarity, candidateLimit);
    }

    public Optional<PoolQuestion> pickUnassigned(Job job, QuestionTag tag, UUID memberId) {
        return poolRepository.pickUnassigned(job, tag, memberId);
    }

    public List<PoolQuestion> getQuestions(List<UUID> ids) {
        Set<UUID> uniqueIds = new HashSet<>(ids);
        List<PoolQuestion> questions = poolRepository.findAllById(uniqueIds);

        if (questions.size() != uniqueIds.size()) {
            throw new BusinessException(ErrorCode.QUESTION_NOT_FOUND);
        }

        return questions;
    }

    public void checkDuplicate(Job job, String question) {
        if (poolRepository.existsByJobAndQuestion(job, question)) {
            throw new BusinessException(ErrorCode.POOL_QUESTION_DUPLICATED);
        }
    }

    public Page<PoolQuestion> getQuestions(Job job, QuestionTag tag, PoolQuestionStatus status, String keyword, Pageable pageable) {
        return poolRepository.findQuestions(job, tag, status, keyword, pageable);
    }

    public List<TagCount> countByTag(Job job, PoolQuestionStatus status, String keyword) {
        return poolRepository.countByTag(job, status, keyword);
    }

    public List<PoolQuestionCount> countQuestions() {
        return poolRepository.countQuestions();
    }
}
