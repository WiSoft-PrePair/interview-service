package io.wisoft.prepair.interview.question.service.pool;

import io.wisoft.prepair.interview.question.entity.PoolQuestion;
import io.wisoft.prepair.interview.question.entity.enums.Job;
import io.wisoft.prepair.interview.question.entity.enums.QuestionTag;
import io.wisoft.prepair.interview.question.repository.PoolQuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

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
}


