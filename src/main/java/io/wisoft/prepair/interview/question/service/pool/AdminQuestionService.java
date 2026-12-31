package io.wisoft.prepair.interview.question.service.pool;

import io.wisoft.prepair.interview.question.entity.PoolQuestion;
import io.wisoft.prepair.interview.question.entity.enums.PoolQuestionStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminQuestionService {

    private final QuestionPoolReader poolReader;

    @Transactional
    public void changeStatus(List<UUID> ids, PoolQuestionStatus status) {
        List<PoolQuestion> questions = poolReader.getQuestions(ids);
        questions.forEach(question -> question.changeStatus(status));
    }
}
