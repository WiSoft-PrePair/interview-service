package io.wisoft.prepair.interview.question.repository;

import io.wisoft.prepair.interview.question.dto.PoolQuestionCount;
import io.wisoft.prepair.interview.question.dto.TagCount;
import io.wisoft.prepair.interview.question.entity.PoolQuestion;
import io.wisoft.prepair.interview.question.entity.enums.Job;
import io.wisoft.prepair.interview.question.entity.enums.PoolQuestionStatus;
import io.wisoft.prepair.interview.question.entity.enums.QuestionTag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PoolQuestionRepository extends JpaRepository<PoolQuestion, UUID> {

    // 똑같은 질문 확인 | 같은 직무에 문장이 같은 질문이 있는지
    boolean existsByJobAndQuestion(Job job, String question);

    // 비슷한 질문 조회 | 같은 직무·분류, 유사도 기준 이상, 가까운 순
    @Query("""
            SELECT p
            FROM PoolQuestion p
            WHERE p.job = :job
                AND p.questionTag = :tag
                AND cosine_distance(p.embedding, :embedding) <= 1.0 - :minSimilarity
            ORDER BY cosine_distance(p.embedding, :embedding) ASC
            LIMIT :candidateLimit
            """)
    List<PoolQuestion> findSimilar(@Param("job") Job job,
                                   @Param("tag") QuestionTag tag,
                                   @Param("embedding") float[] embedding,
                                   @Param("minSimilarity") double minSimilarity,
                                   @Param("candidateLimit") int candidateLimit);

    // 질문 받기 | 회원이 안 받은 공개 질문 하나, 무작위
    @Query("""
            SELECT p
            FROM PoolQuestion p
            WHERE p.job = :job
                AND p.questionTag = :tag
                AND p.status = io.wisoft.prepair.interview.question.entity.enums.PoolQuestionStatus.PUBLIC
                AND NOT EXISTS (
                    SELECT 1
                    FROM Question q
                    WHERE q.memberId = :memberId
                        AND q.poolQuestion.id = p.id)
            ORDER BY function('random')
            LIMIT 1
            """)
    Optional<PoolQuestion> pickUnassigned(@Param("job") Job job,
                                          @Param("tag") QuestionTag tag,
                                          @Param("memberId") UUID memberId);

    // 질문 목록 | 직무·분류·상태·검색어 선택, 정렬과 페이지는 Pageable
    @Query("""
            SELECT p
            FROM PoolQuestion p
            WHERE p.job = COALESCE(:job, p.job)
                AND p.questionTag = COALESCE(:tag, p.questionTag)
                AND p.status = COALESCE(:status, p.status)
                AND LOWER(REPLACE(p.question, ' ', '')) LIKE CONCAT('%', COALESCE(:keyword, ''), '%') ESCAPE '\\'
            """)

    Page<PoolQuestion> findQuestions(@Param("job") Job job,
                                     @Param("tag") QuestionTag tag,
                                     @Param("status") PoolQuestionStatus status,
                                     @Param("keyword") String keyword,
                                     Pageable pageable);

    // 분류별 개수 | 직무·상태·검색어 선택, 분류마다 집계
    @Query("""
            SELECT new io.wisoft.prepair.interview.question.dto.TagCount(p.questionTag, COUNT(p))
            FROM PoolQuestion p
            WHERE p.job = COALESCE(:job, p.job)
                AND p.status = COALESCE(:status, p.status)
                AND LOWER(REPLACE(p.question, ' ', '')) LIKE CONCAT('%', COALESCE(:keyword, ''), '%') ESCAPE '\\'
            GROUP BY p.questionTag
            """)
    List<TagCount> countByTag(@Param("job") Job job,
                              @Param("status") PoolQuestionStatus status,
                              @Param("keyword") String keyword);

    // 질문 현황 | 직무·분류·상태 조합마다 집계, 질문이 없는 조합은 나오지 않음
    @Query("""
            SELECT new io.wisoft.prepair.interview.question.dto.PoolQuestionCount(p.job, p.questionTag, p.status, COUNT(p))
            FROM PoolQuestion p
            GROUP BY p.job, p.questionTag, p.status
            """)
    List<PoolQuestionCount> countQuestions();
}
