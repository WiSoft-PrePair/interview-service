package io.wisoft.prepair.interview.video.repository;

import io.wisoft.prepair.interview.video.entity.VideoSession;
import io.wisoft.prepair.interview.video.entity.enums.VideoReportStatus;
import io.wisoft.prepair.interview.video.entity.enums.VideoSessionStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VideoSessionRepository extends JpaRepository<VideoSession, UUID> {

    // 오늘 시작한 면접 수 | 회원이 오늘 배정받은 세션 개수
    @Query("""
            SELECT COUNT(s)
            FROM VideoSession s
            WHERE s.memberId = :memberId
                AND s.assignedDate = :today
            """)
    int countToday(@Param("memberId") UUID memberId,
                   @Param("today") LocalDate today);

    // 면접 목록 | 끝낸 면접 중 리포트 대상만, 세트 선택, 커서 이전, 최신순
    @Query("""
            SELECT s
            FROM VideoSession s
            WHERE s.memberId = :memberId
                AND s.sessionStatus = io.wisoft.prepair.interview.video.entity.enums.VideoSessionStatus.DONE
                AND s.reportStatus <> io.wisoft.prepair.interview.video.entity.enums.VideoReportStatus.NONE
                AND s.setNo = COALESCE(:setNo, s.setNo)
                AND (CAST(:cursor AS Instant) IS NULL OR s.createdAt < :cursor)
            ORDER BY s.createdAt DESC
            """)
    Slice<VideoSession> findHistory(@Param("memberId") UUID memberId,
                                    @Param("setNo") Integer setNo,
                                    @Param("cursor") Instant cursor,
                                    Pageable pageable);

    // 내 세션 | 세션 ID와 회원이 모두 맞는 세션
    @Query("""
            SELECT s
            FROM VideoSession s
            WHERE s.id = :sessionId
                AND s.memberId = :memberId
            """)
    Optional<VideoSession> findOwned(@Param("sessionId") UUID sessionId,
                                     @Param("memberId") UUID memberId);

    // 상태 변경 | 진행 중인 세션만 세션·리포트 상태를 바꿈
    @Modifying
    @Query("""
            UPDATE VideoSession s
            SET s.sessionStatus = :sessionStatus,
                s.reportStatus = :reportStatus,
                s.updatedAt = :now
            WHERE s.id = :sessionId
                AND s.sessionStatus = io.wisoft.prepair.interview.video.entity.enums.VideoSessionStatus.IN_PROGRESS
            """)
    int markStatus(@Param("sessionId") UUID sessionId,
                   @Param("sessionStatus") VideoSessionStatus sessionStatus,
                   @Param("reportStatus") VideoReportStatus reportStatus,
                   @Param("now") Instant now);

    // 리포트 대상 | 면접 종료(DONE) + 리포트 대기(PENDING) + 평가 중인 답변 없음, 오래된 순
    @Query("""
            SELECT s.id
            FROM VideoSession s
            WHERE s.sessionStatus = io.wisoft.prepair.interview.video.entity.enums.VideoSessionStatus.DONE
                AND s.reportStatus = io.wisoft.prepair.interview.video.entity.enums.VideoReportStatus.PENDING
                AND NOT EXISTS (
                    SELECT a
                    FROM VideoAnswer a
                    WHERE a.videoSession.id = s.id
                        AND a.status = io.wisoft.prepair.interview.video.entity.enums.VideoAnswerStatus.PENDING
                )
            ORDER BY s.updatedAt
            """)
    List<UUID> getReportTargetIds();

    // 리포트 상태 변경 | 현재 리포트 상태가 expected인 세션만
    @Modifying
    @Query("""
            UPDATE VideoSession s
            SET s.reportStatus = :next,
                s.updatedAt = :now
            WHERE s.id = :sessionId
                AND s.reportStatus = :expected
            """)
    int markReportStatus(@Param("sessionId") UUID sessionId,
                         @Param("expected") VideoReportStatus expected,
                         @Param("next") VideoReportStatus next,
                         @Param("now") Instant now);

    // 세션 잠금 | 제출·종료가 겹치지 않도록 세션 행을 잠그고 조회
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT s
            FROM VideoSession s
            WHERE s.id = :sessionId
            """)
    Optional<VideoSession> findForUpdate(@Param("sessionId") UUID sessionId);
}
