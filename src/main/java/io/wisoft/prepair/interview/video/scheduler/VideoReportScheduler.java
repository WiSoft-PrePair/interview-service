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
        // 01. 리포트 처리 대상 조회 | 제출한 답변의 리뷰, 영상 준비가 모두 끝난 세션
        List<UUID> sessionIds = videoReader.getReportTargetIds();

        for (UUID sessionId : sessionIds) {
            // 02. 리포트 처리 | 분석과 영상 준비를 모두 마친 답변이 있으면 생성하고 없으면 실패 처리
            videoWriter.startReport(sessionId);
        }
    }
}
