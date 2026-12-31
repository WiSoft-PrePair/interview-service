package io.wisoft.prepair.interview.question.service.pool;

import io.wisoft.prepair.interview.external.openai.dto.GeneratedQuestion;
import io.wisoft.prepair.interview.question.entity.enums.Job;
import io.wisoft.prepair.interview.question.entity.enums.PoolQuestionStatus;
import io.wisoft.prepair.interview.question.entity.enums.QuestionTag;
import io.wisoft.prepair.interview.question.entity.PoolQuestion;
import io.wisoft.prepair.interview.question.repository.PoolQuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Component
@Transactional
@RequiredArgsConstructor
public class QuestionPoolWriter {

    private final PoolQuestionRepository poolRepository;

    public void saveGenerated(Job job, QuestionTag tag, List<GeneratedQuestion> questions, List<float[]> embeddings, Set<Integer> duplicateIndexes) {
        List<PoolQuestion> poolQuestions = new ArrayList<>();

        for (int i = 0; i < questions.size(); i++) {
            if (duplicateIndexes.contains(i)) {
                continue;
            }
            poolQuestions.add(new PoolQuestion(job, questions.get(i).question(), tag, embeddings.get(i)));
        }

        poolRepository.saveAll(poolQuestions);
    }

    public void saveManual(Job job, QuestionTag tag, String question, float[] embedding) {
        PoolQuestion poolQuestion = new PoolQuestion(job, question, tag, embedding);
        poolQuestion.changeStatus(PoolQuestionStatus.PUBLIC);
        poolRepository.save(poolQuestion);
    }
}
