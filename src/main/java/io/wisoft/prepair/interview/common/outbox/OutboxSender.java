package io.wisoft.prepair.interview.common.outbox;

import io.awspring.cloud.sqs.operations.SqsTemplate;
import io.wisoft.prepair.interview.common.outbox.entity.Outbox;
import io.wisoft.prepair.interview.common.outbox.entity.OutboxType;
import io.wisoft.prepair.interview.common.outbox.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxSender {

    private final SqsTemplate sqsTemplate;
    private final OutboxRepository outboxRepository;

    @Value("${spring.cloud.aws.sqs.review-queue}")
    private String reviewQueue;

    @Value("${spring.cloud.aws.sqs.report-queue}")
    private String reportQueue;

    @Transactional
    public boolean sendNext(OutboxType type) {
        Instant now = Instant.now();

        List<Outbox> outboxes = outboxRepository.findPendingForUpdate(
                type, now, PageRequest.of(0, 1)
        );

        if (outboxes.isEmpty()) {
            return false;
        }

        Outbox outbox = outboxes.getFirst();
        try {
            sqsTemplate.send(queueOf(type), outbox.getAggregateId().toString());
            outboxRepository.delete(outbox);
            log.info("[Outbox] SQS 전송 완료: outboxId={}, type={}, aggregateId={}",
                    outbox.getId(), type, outbox.getAggregateId());
        } catch (Exception e) {
            outbox.deferRetry(Instant.now());
            log.warn("[Outbox] SQS 전송 실패: outboxId={}, type={}, attempt={}, nextAttemptAt={}",
                    outbox.getId(), type, outbox.getAttemptCount(), outbox.getNextAttemptAt(), e);
        }

        return true;
    }

    private String queueOf(OutboxType type) {
        return switch (type) {
            case ANSWER_REVIEW -> reviewQueue;
            case SESSION_REPORT -> reportQueue;
        };
    }
}
