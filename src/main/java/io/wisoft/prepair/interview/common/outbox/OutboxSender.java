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

    @Value("${spring.cloud.aws.sqs.prepare-queue}")
    private String prepareQueue;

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
            log.atInfo()
                    .addKeyValue("outboxId", outbox.getId())
                    .addKeyValue("type", type)
                    .addKeyValue("aggregateId", outbox.getAggregateId())
                    .log("[Outbox] SQS 전송 완료");
        } catch (Exception e) {
            outbox.deferRetry(Instant.now());
            log.atWarn()
                    .setCause(e)
                    .addKeyValue("outboxId", outbox.getId())
                    .addKeyValue("type", type)
                    .addKeyValue("aggregateId", outbox.getAggregateId())
                    .addKeyValue("attempt", outbox.getAttemptCount())
                    .addKeyValue("nextAttemptAt", outbox.getNextAttemptAt())
                    .log("[Outbox] SQS 전송 실패 | 재시도 예약");
        }
        return true;
    }

    private String queueOf(OutboxType type) {
        return switch (type) {
            case ANSWER_REVIEW -> reviewQueue;
            case VIDEO_PREPARE -> prepareQueue;
            case SESSION_REPORT -> reportQueue;
        };
    }
}
