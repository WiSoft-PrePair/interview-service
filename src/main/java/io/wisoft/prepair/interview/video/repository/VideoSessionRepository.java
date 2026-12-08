package io.wisoft.prepair.interview.video.repository;

import io.wisoft.prepair.interview.video.entity.VideoSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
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

    // 내 세션 | 세션 ID와 회원이 모두 맞는 세션
    @Query("""
            SELECT s
            FROM VideoSession s
            WHERE s.id = :sessionId
                AND s.memberId = :memberId
            """)
    Optional<VideoSession> findOwned(@Param("sessionId") UUID sessionId,
                                     @Param("memberId") UUID memberId);
}
