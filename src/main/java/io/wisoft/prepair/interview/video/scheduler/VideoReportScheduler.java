package io.wisoft.prepair.interview.video.scheduler;

import io.wisoft.prepair.interview.video.service.analysis.SessionReporter;
import io.wisoft.prepair.interview.video.service.VideoReader;
import io.wisoft.prepair.interview.video.service.VideoWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class VideoReportScheduler {

    private final VideoReader videoReader;
    private final VideoWriter videoWriter;
    private final SessionReporter sessionReporter;

    @Scheduled(fixedDelayString = "${video.report.poll-delay}")
    public void execute() {
        // 01. 리포트를 생성할 세션 조회 | 면접 세션 DONE, 리포트 PENDING, 제출한 답변 모두 DONE 또는 FAILED
        List<UUID> sessionIds = videoReader.getReportTargetIds();

        for (UUID sessionId : sessionIds) {
            // 02. 리포트 상태 변경 | PENDING일 때만 GENERATING으로 바꿔 중복 실행 방지
            if (!videoWriter.startReport(sessionId)) {
                continue;
            }

            // 03. 리포트 생성 시작 | 영상 분석·지표 계산·저장을 비동기로 수행
            try {
                sessionReporter.report(sessionId);
            } catch (TaskRejectedException e) {
                log.error("[화상 면접] 리포트 생성 실패: sessionId={}", sessionId, e);
                videoWriter.failReport(sessionId);
            }
        }
    }
}
