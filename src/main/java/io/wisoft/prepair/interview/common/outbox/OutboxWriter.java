package io.wisoft.prepair.interview.common.outbox;

import io.wisoft.prepair.interview.common.outbox.entity.Outbox;
import io.wisoft.prepair.interview.common.outbox.entity.OutboxType;
import io.wisoft.prepair.interview.common.outbox.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class OutboxWriter {

    private final OutboxRepository outboxRepository;

    @Transactional(propagation = Propagation.MANDATORY)
    public void append(OutboxType type, UUID aggregateId) {
        outboxRepository.save(
                new Outbox(type, aggregateId)
        );
    }
}
