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

    // 면접 횟수 | 회원이 지정한 날짜에 배정받은 세션 수 조회
    @Query("""
            SELECT COUNT(s)
            FROM VideoSession s
            WHERE s.memberId = :memberId
                AND s.assignedDate = :date
            """)
    int countByDate(@Param("memberId") UUID memberId,
                    @Param("date") LocalDate date);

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
    Slice<VideoSession> findCompletedSessions(@Param("memberId") UUID memberId,
                                              @Param("setNo") Integer setNo,
                                              @Param("cursor") Instant cursor,
                                              Pageable pageable);

    // 내 세션 | 회원이 소유한 세션 조회
    @Query("""
            SELECT s
            FROM VideoSession s
            WHERE s.id = :sessionId
                AND s.memberId = :memberId
            """)
    Optional<VideoSession> findOwned(@Param("memberId") UUID memberId,
                                     @Param("sessionId") UUID sessionId);

    // 리포트 대상 | 면접 종료(DONE) + 리포트 대기(PENDING) + 분석·영상 준비 중인 답변 없음, 오래된 순
    @Query("""
            SELECT s.id
            FROM VideoSession s
            WHERE s.sessionStatus = io.wisoft.prepair.interview.video.entity.enums.VideoSessionStatus.DONE
                AND s.reportStatus = io.wisoft.prepair.interview.video.entity.enums.VideoReportStatus.PENDING
                AND NOT EXISTS (
                    SELECT a
                    FROM VideoAnswer a
                    WHERE a.videoSession.id = s.id
                        AND (
                             a.answerStatus = io.wisoft.prepair.interview.video.entity.enums.VideoAnswerStatus.PENDING
                             OR a.prepareStatus = io.wisoft.prepair.interview.video.entity.enums.VideoPrepareStatus.PENDING
                             )
                )
            ORDER BY s.updatedAt
            """)
    List<UUID> findReportTargetIds();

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

    // 내 세션 잠금 | 세션 소유권 확인 및 동시성 제어
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT s
            FROM VideoSession s
            WHERE s.id = :sessionId
                AND s.memberId = :memberId
            """)
    Optional<VideoSession> findOwnedForUpdate(
            @Param("memberId") UUID memberId,
            @Param("sessionId") UUID sessionId);

    // 만료 대상 | 기준 시각 전에 시작했지만 아직 진행 중(IN_PROGRESS)인 세션, 오래된 순
    @Query("""
            SELECT s
            FROM VideoSession s
            WHERE s.sessionStatus = io.wisoft.prepair.interview.video.entity.enums.VideoSessionStatus.IN_PROGRESS
                AND s.createdAt < :cutoff
            ORDER BY s.createdAt
            """)
    List<VideoSession> findExpiredSessions(@Param("cutoff") Instant cutoff);
}
