package io.wisoft.prepair.interview.video.repository;

import io.wisoft.prepair.interview.video.entity.VideoAnswer;
import io.wisoft.prepair.interview.video.entity.enums.VideoAnswerStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VideoAnswerRepository extends JpaRepository<VideoAnswer, UUID> {

    // 답변 실패 | 평가 대기(PENDING)일 때만 FAILED로
    @Modifying
    @Query("""
            UPDATE VideoAnswer a
            SET a.status = io.wisoft.prepair.interview.video.entity.enums.VideoAnswerStatus.FAILED,
                a.updatedAt = :now
            WHERE a.id = :answerId
                AND a.status = io.wisoft.prepair.interview.video.entity.enums.VideoAnswerStatus.PENDING
            """)
    int markFailed(@Param("answerId") UUID answerId,
                   @Param("now") Instant now);

    // 답변과 세션 | 답변 ID가 같은 답변을 세션과 함께
    @Query("""
            SELECT a
            FROM VideoAnswer a
            JOIN FETCH a.videoSession
            WHERE a.id = :answerId
            """)
    Optional<VideoAnswer> findWithSession(@Param("answerId") UUID answerId);

    // 답변 존재 여부 | 해당 세션에 제출된 답변 확인
    boolean existsByVideoSessionId(UUID sessionId);

    // 답변 상태 확인 | 해당 세션에 지정한 상태의 답변이 있는지 확인
    boolean existsByVideoSessionIdAndStatus(UUID sessionId, VideoAnswerStatus status);

    // 완료 답변 | 세션의 DONE 답변을 세션과 함께, seq 순
    @Query("""
            SELECT a
            FROM VideoAnswer a
            JOIN FETCH a.videoSession
            WHERE a.videoSession.id = :sessionId
                AND a.status = io.wisoft.prepair.interview.video.entity.enums.VideoAnswerStatus.DONE
            ORDER BY a.seq
            """)
    List<VideoAnswer> findReviewedAnswers(@Param("sessionId") UUID sessionId);

    // 답변 잠금 | 평가 결과 저장이 겹치지 않도록 답변 행을 잠그고 조회
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT a
            FROM VideoAnswer a
            WHERE a.id = :answerId
            """)
    Optional<VideoAnswer> findForUpdate(@Param("answerId") UUID answerId);

    // 제출 답변 | 세션에 제출된 전체 답변을 seq 순으로 조회
    List<VideoAnswer> findAllByVideoSessionIdOrderBySeqAsc(UUID sessionId);
}
