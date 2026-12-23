package io.wisoft.prepair.interview.common.outbox;

import io.wisoft.prepair.interview.common.outbox.entity.OutboxType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxPublisher {

    private static final int BATCH_SIZE = 100;

    private final OutboxSender outboxSender;

    @Scheduled(fixedDelayString = "${scheduler.outbox-delay}")
    public void publish() {
        for (OutboxType type : OutboxType.values()) {
            publish(type);
        }
    }

    private void publish(OutboxType type) {
        int processed = 0;

        try {
            while (processed < BATCH_SIZE && outboxSender.sendNext(type)) {
                processed++;
            }
        } catch (Exception e) {
            log.atError()
                    .setCause(e)
                    .addKeyValue("type", type)
                    .addKeyValue("processed", processed)
                    .log("[Outbox] 발행 중단 | 다음 주기에 재시도");
        }
    }
}
