package io.wisoft.prepair.interview.video.repository;

import io.wisoft.prepair.interview.video.entity.VideoAnswer;
import io.wisoft.prepair.interview.video.entity.enums.VideoAnswerStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VideoAnswerRepository extends JpaRepository<VideoAnswer, UUID> {

    // 상태 변경 | 분석 결과에 따라 DONE·FAILED로
    @Modifying
    @Query("""
            UPDATE VideoAnswer a
            SET a.status = :status,
                a.updatedAt = :now
            WHERE a.id = :answerId
            """)
    void markStatus(@Param("answerId") UUID answerId,
                    @Param("status") VideoAnswerStatus status,
                    @Param("now") Instant now);

    // 답변과 세션 | 답변 ID가 같은 답변을 세션과 함께
    @Query("""
            SELECT a
            FROM VideoAnswer a
            JOIN FETCH a.videoSession
            WHERE a.id = :answerId
            """)
    Optional<VideoAnswer> findWithSession(@Param("answerId") UUID answerId);

    // 세션 답변 수 | 세션에 제출된 답변
    @Query("""  
            SELECT COUNT(*)
            FROM VideoAnswer a
            WHERE a.videoSession.id = :sessionId
            """)
    int countInSession(@Param("sessionId") UUID sessionId);

    // 완료 답변 | 세션의 DONE 답변을 세션과 함께, seq 순
    @Query("""
            SELECT a
            FROM VideoAnswer a
            JOIN FETCH a.videoSession
            WHERE a.videoSession.id = :sessionId
                AND a.status = io.wisoft.prepair.interview.video.entity.enums.VideoAnswerStatus.DONE
            ORDER BY a.seq
            """)
    List<VideoAnswer> findDone(@Param("sessionId") UUID sessionId);
}
