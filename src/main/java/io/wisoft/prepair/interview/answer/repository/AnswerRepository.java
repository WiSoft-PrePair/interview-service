package io.wisoft.prepair.interview.answer.repository;

import io.wisoft.prepair.interview.answer.entity.Answer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface AnswerRepository extends JpaRepository<Answer, UUID> {

    // 답변 기록 | 질문의 답변 전체, 오래된 순
    @Query("""
            SELECT a
            FROM Answer a
            WHERE a.question.id = :questionId
            ORDER BY a.createdAt ASC
            """)
    List<Answer> findHistory(@Param("questionId") UUID questionId);
}
