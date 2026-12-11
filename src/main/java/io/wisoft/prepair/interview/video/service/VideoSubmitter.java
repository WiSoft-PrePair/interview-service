package io.wisoft.prepair.interview.video.service;

import io.wisoft.prepair.interview.common.exception.BusinessException;
import io.wisoft.prepair.interview.common.exception.ErrorCode;
import io.wisoft.prepair.interview.external.storage.S3Keys;
import io.wisoft.prepair.interview.external.storage.S3Reader;
import io.wisoft.prepair.interview.video.dto.response.VideoAnswerResponse;
import io.wisoft.prepair.interview.video.entity.VideoAnswer;
import io.wisoft.prepair.interview.video.entity.VideoSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class VideoSubmitter {

    private final VideoReader videoReader;
    private final VideoWriter videoWriter;
    private final VideoReviewer videoReviewer;
    private final S3Reader s3Reader;

    public VideoAnswerResponse submitAnswer(UUID memberId, UUID sessionId, int seq) {
        // 01. 세션 확인 | 남의 면접이나 종료된 면접에는 제출 불가
        VideoSession session = videoReader.getActiveSession(sessionId, memberId);

        // 02. 업로드 확인 | 음성·영상을 모두 올린 답변만 허용
        checkUploaded(S3Keys.answerAudio(sessionId, seq), ErrorCode.AUDIO_NOT_UPLOADED);
        checkUploaded(S3Keys.answerVideo(sessionId, seq), ErrorCode.VIDEO_NOT_UPLOADED);

        // 03. 답변 저장 | PENDING으로 저장해 리뷰 대상으로 등록
        VideoAnswer answer = videoWriter.saveAnswer(session, seq);

        // 04. 답변 리뷰 시작 | STT·질의응답 평가는 비동기로 수행
        videoReviewer.reviewAnswer(answer.getId());

        return VideoAnswerResponse.from(answer);
    }

    private void checkUploaded(String key, ErrorCode errorCode) {
        if (!s3Reader.exists(key)) {
            throw new BusinessException(errorCode);
        }
    }
}
