package io.wisoft.prepair.interview.common.outbox;

import io.awspring.cloud.sqs.operations.SqsTemplate;
import io.wisoft.prepair.interview.common.outbox.entity.Outbox;
import io.wisoft.prepair.interview.common.outbox.entity.OutboxType;
import io.wisoft.prepair.interview.common.outbox.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxPublisher {

    private final OutboxRepository outboxRepository;
    private final SqsTemplate sqsTemplate;

    @Value("${aws.sqs.review-queue}")
    private String reviewQueue;

    @Value("${aws.sqs.report-queue}")
    private String reportQueue;

    @Scheduled(fixedDelayString = "${scheduler.outbox-delay}")
    public void publish() {
        for (OutboxType type : OutboxType.values()) {
            // 01. 보낼 작업 조회 | 작업 종류별로 PENDING을 오래된 순으로 최대 100건
            List<Outbox> outboxes = outboxRepository.findPending(type, PageRequest.of(0, 100));
            String queue = queueOf(type);

            for (Outbox outbox : outboxes) {
                // 02. SQS 전송 | 실패하면 PENDING으로 남겨 다음 주기에 다시 전송
                try {
                    sqsTemplate.send(queue, outbox.getAggregateId().toString());
                } catch (Exception e) {
                    log.warn("[Outbox] 전송 실패: outboxId={}, type={}", outbox.getId(), type, e);
                    continue;
                }

                // 03. 전송 완료 표시 | SENT로 변경하여 다시 보내지 않음
                outbox.markSent();
                outboxRepository.save(outbox);
            }
        }
    }

    private String queueOf(OutboxType type) {
        return switch (type) {
            case ANSWER_REVIEW -> reviewQueue;
            case SESSION_REPORT -> reportQueue;
        };
    }
}
