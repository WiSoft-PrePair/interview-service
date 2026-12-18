package io.wisoft.prepair.interview.common.outbox.entity;

import io.wisoft.prepair.interview.common.support.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Outbox extends BaseTimeEntity {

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

    public Outbox(OutboxType type, UUID aggregateId) {
        this.type = type;
        this.aggregateId = aggregateId;
    }

    public void markSent() {
        this.status = OutboxStatus.SENT;
    }
}
