package io.wisoft.prepair.interview.video.scheduler;

import io.wisoft.prepair.interview.video.entity.VideoSession;
import io.wisoft.prepair.interview.video.service.VideoReader;
import io.wisoft.prepair.interview.video.service.VideoWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
public class SessionExpireScheduler {

    private static final Duration EXPIRE_AFTER = Duration.ofHours(1);

    private final VideoReader videoReader;
    private final VideoWriter videoWriter;

    @Scheduled(fixedDelayString = "${scheduler.session-expire-delay}")
    public void execute() {
        // 01. 대상 조회 | 세션을 시작한 지 1시간이 지났지만 종료되지 않은 세션
        Instant cutoff = Instant.now().minus(EXPIRE_AFTER);
        List<VideoSession> sessions = videoReader.getExpiredSessions(cutoff);

        // 02. 면접 종료 | 제출한 답변이 있으면 리포트 대기, 없으면 리포트 없이 종료
        for (VideoSession session : sessions) {
            videoWriter.closeSession(session.getMemberId(), session.getId());
        }
    }
}
