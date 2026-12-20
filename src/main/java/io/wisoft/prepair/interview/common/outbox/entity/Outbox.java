package io.wisoft.prepair.interview.common.outbox.entity;

import io.wisoft.prepair.interview.common.support.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Table(
        name = "outbox",
        indexes = @Index(
                name = "idx_outbox_type_created_at",
                columnList = "type, created_at"
        )
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Outbox extends BaseTimeEntity {

    private static final long RETRY_DELAY_SECONDS = 30;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private OutboxType type;

    @Column(nullable = false, updatable = false)
    private UUID aggregateId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OutboxStatus status = OutboxStatus.PENDING;

    @ColumnDefault("0")
    @Column(nullable = false)
    private int attemptCount;

    private Instant nextAttemptAt;

    public Outbox(OutboxType type, UUID aggregateId) {
        this.type = type;
        this.aggregateId = aggregateId;
    }

    public void deferRetry(Instant now) {
        this.attemptCount++;
        this.nextAttemptAt = now.plusSeconds(RETRY_DELAY_SECONDS);
    }
}
