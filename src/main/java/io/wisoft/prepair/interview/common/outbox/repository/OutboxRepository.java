package io.wisoft.prepair.interview.common.outbox.repository;

import io.wisoft.prepair.interview.common.outbox.entity.Outbox;
import io.wisoft.prepair.interview.common.outbox.entity.OutboxType;
import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface OutboxRepository extends JpaRepository<Outbox, UUID> {

    // 보낼 작업 잠금 | 다른 서버가 잠근 행은 건너뛰고, 다음 시도 시각이 지난 대기 행을 오래된 순으로
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "-2"))
    @Query("""
            SELECT o
            FROM Outbox o
            WHERE o.type = :type
                AND o.status = io.wisoft.prepair.interview.common.outbox.entity.OutboxStatus.PENDING
                AND (o.nextAttemptAt IS NULL OR o.nextAttemptAt <= :now)
            ORDER BY o.createdAt
            """)
    List<Outbox> findPendingForUpdate(@Param("type") OutboxType type,
                                      @Param("now") Instant now,
                                      Pageable pageable);
}
