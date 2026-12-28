package io.wisoft.prepair.interview.video.service.progress;

import io.wisoft.prepair.interview.video.service.VideoReader;
import io.wisoft.prepair.interview.video.service.VideoWriter;
import io.wisoft.prepair.interview.common.exception.BusinessException;
import io.wisoft.prepair.interview.common.exception.ErrorCode;
import io.wisoft.prepair.interview.external.storage.S3Keys;
import io.wisoft.prepair.interview.external.storage.S3Reader;
import io.wisoft.prepair.interview.video.dto.response.VideoAnswerResponse;
import io.wisoft.prepair.interview.video.entity.VideoAnswer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class VideoSubmitter {

    private final VideoReader videoReader;
    private final VideoWriter videoWriter;
    private final S3Reader s3Reader;

    public VideoAnswerResponse submitAnswer(UUID memberId, UUID sessionId, int seq) {
        // 01. 세션 검증 | 회원의 세션 소유권과 면접 진행 상태 확인
        videoReader.validateActiveSession(memberId, sessionId);

        // 02. 업로드 확인 | 음성·영상을 모두 올린 답변만 허용
        checkUploaded(S3Keys.answerAudio(sessionId, seq), ErrorCode.AUDIO_NOT_UPLOADED);
        checkUploaded(S3Keys.answerVideo(sessionId, seq), ErrorCode.VIDEO_NOT_UPLOADED);

        // 03. 답변 저장 | PENDING으로 저장하고 답변 분석·영상 준비 작업을 Outbox에 등록
        VideoAnswer answer = videoWriter.saveAnswer(sessionId, seq);

        return VideoAnswerResponse.from(answer);
    }

    private void checkUploaded(String key, ErrorCode errorCode) {
        if (!s3Reader.exists(key)) {
            throw new BusinessException(errorCode);
        }
    }
}
