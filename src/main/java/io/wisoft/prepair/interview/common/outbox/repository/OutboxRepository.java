package io.wisoft.prepair.interview.common.outbox.repository;

import io.wisoft.prepair.interview.common.outbox.entity.Outbox;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface OutboxRepository extends JpaRepository<Outbox, UUID> {

    // 보낼 작업 | 전송 대기(PENDING), 오래된 순
    @Query("""
            SELECT o
            FROM Outbox o
            WHERE o.status = io.wisoft.prepair.interview.common.outbox.entity.OutboxStatus.PENDING
            ORDER BY o.createdAt
            """)
    List<Outbox> findPending(Pageable pageable);
}
