package io.wisoft.prepair.interview.question.repository;

import io.wisoft.prepair.interview.question.dto.TagCount;
import io.wisoft.prepair.interview.question.entity.Question;
import io.wisoft.prepair.interview.question.entity.enums.QuestionStatus;
import io.wisoft.prepair.interview.question.entity.enums.QuestionTag;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface QuestionRepository extends JpaRepository<Question, UUID> {

    // 오늘 받은 수 | 회원이 오늘 받은 질문 개수
    @Query("""
            SELECT COUNT(q)
            FROM Question q
            WHERE q.memberId = :memberId
                AND q.assignedDate = :today
            """)
    int countToday(@Param("memberId") UUID memberId,
                   @Param("today") LocalDate today);

    // 질문 목록 | 분류·검색어 선택, 커서 이전, 최신순
    @Query("""
            SELECT q
            FROM Question q
            WHERE q.memberId = :memberId
                AND q.questionTag = COALESCE(:tag, q.questionTag)
                AND LOWER(REPLACE(q.question, ' ', '')) LIKE CONCAT('%', COALESCE(:keyword, ''), '%') ESCAPE '\\'
                AND (CAST(:cursor AS Instant) IS NULL OR q.createdAt < :cursor)
            ORDER BY q.createdAt DESC
            """)
    Slice<Question> findHistory(@Param("memberId") UUID memberId,
                                @Param("tag") QuestionTag tag,
                                @Param("keyword") String keyword,
                                @Param("cursor") Instant cursor,
                                Pageable pageable);

    // 분류별 개수 | 회원의 질문을 분류마다 집계
    @Query("""
            SELECT new io.wisoft.prepair.interview.question.dto.TagCount(q.questionTag, COUNT(q))
            FROM Question q
            WHERE q.memberId = :memberId
            GROUP BY q.questionTag
            """)
    List<TagCount> countByTag(@Param("memberId") UUID memberId);

    // 본인 질문 조회 | 질문 id와 회원 id가 모두 맞을 때만
    @Query("""
            SELECT q
            FROM Question q
            WHERE q.id = :questionId
                AND q.memberId = :memberId
            """)
    Optional<Question> findOwned(@Param("questionId") UUID questionId,
                                 @Param("memberId") UUID memberId);

    // 답변 완료 처리 | 상태를 ANSWERED로
    @Modifying
    @Query("""
            UPDATE Question q
            SET q.status = :answered,
                q.updatedAt = :now
            WHERE q.id = :questionId
            """)
    void markAnswered(@Param("questionId") UUID questionId,
                      @Param("answered") QuestionStatus answered,
                      @Param("now") Instant now);
}
