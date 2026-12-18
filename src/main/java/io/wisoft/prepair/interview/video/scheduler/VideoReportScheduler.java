package io.wisoft.prepair.interview.video.scheduler;

import io.wisoft.prepair.interview.video.service.VideoReader;
import io.wisoft.prepair.interview.video.service.VideoWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class VideoReportScheduler {

    private final VideoReader videoReader;
    private final VideoWriter videoWriter;

    @Scheduled(fixedDelayString = "${scheduler.video-report-delay}")
    public void execute() {
        // 01. 리포트를 생성할 세션 조회 | 면접 세션 DONE, 리포트 PENDING, 제출한 답변 모두 DONE 또는 FAILED
        List<UUID> sessionIds = videoReader.getReportTargetIds();

        for (UUID sessionId : sessionIds) {
            // 02. 리포트 시작 | PENDING일 때만 GENERATING으로 바꾸고 생성 작업을 Outbox에 등록
            videoWriter.startReport(sessionId);
        }
    }
}
