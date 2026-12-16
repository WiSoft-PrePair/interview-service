package io.wisoft.prepair.interview.video.service.progress;

import io.wisoft.prepair.interview.video.entity.VideoSession;
import io.wisoft.prepair.interview.video.service.VideoWriter;
import io.wisoft.prepair.interview.video.dto.response.VideoCloseResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class VideoCloser {

    private final VideoWriter videoWriter;

    public VideoCloseResponse closeSession(UUID memberId, UUID sessionId) {
        // 01. 면접 종료 | 이미 종료된 면접은 기존 세션과 리포트 상태를 그대로 반환
        VideoSession session = videoWriter.closeSession(memberId, sessionId);
        return VideoCloseResponse.of(session);
    }
}
