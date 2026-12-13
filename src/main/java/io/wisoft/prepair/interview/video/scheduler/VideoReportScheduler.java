package io.wisoft.prepair.interview.video.scheduler;

import io.wisoft.prepair.interview.video.service.analysis.SessionReporter;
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
    private final SessionReporter sessionReporter;

    @Scheduled(fixedDelayString = "${video.report.poll-delay}")
    public void execute() {
        // 01. 대상 조회 | 모든 답변의 평가가 끝났고(PENDING 없음) 면접도 종료된(DONE) 세션
        List<UUID> sessionIds = videoReader.getReportTargetIds();

        for (UUID sessionId : sessionIds) {
            // 02. 리포트 상태 변경 | PENDING일 때만 GENERATING으로 바꿔 중복 실행 방지
            if (!videoWriter.startReport(sessionId)) {
                continue;
            }
            // 03. 리포트 생성 시작 | 영상 분석·지표 계산·저장을 비동기로 수행
            sessionReporter.report(sessionId);
        }
    }
}