package io.wisoft.prepair.interview.video.service.progress;

import io.wisoft.prepair.interview.video.service.VideoReader;
import io.wisoft.prepair.interview.video.service.VideoWriter;
import io.wisoft.prepair.interview.video.dto.response.VideoCloseResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class VideoCloser {

    private final VideoReader videoReader;
    private final VideoWriter videoWriter;

    public VideoCloseResponse closeSession(UUID memberId, UUID sessionId) {
        // 01. 세션 확인 | 남의 면접은 종료 불가
        videoReader.getSession(sessionId, memberId);

        // 02. 세션 종료 | 진행 중일 때만 DONE 처리, 답변이 있으면 리포트 대기
        videoWriter.closeSession(sessionId);

        return VideoCloseResponse.of(
                videoReader.getSession(sessionId, memberId)
        );
    }
}
