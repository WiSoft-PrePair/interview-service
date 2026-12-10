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
    private final VideoAnalyzer videoAnalyzer;
    private final S3Reader s3Reader;

    public VideoAnswerResponse submit(UUID memberId, UUID sessionId, int seq) {
        // 01. 세션 확인 | 남의 면접에 제출하지 못하게
        VideoSession session = videoReader.getSession(sessionId, memberId);

        // 02. 영상 확인 | 올리지 않은 답변이 분석되지 않게
        checkUploaded(S3Keys.answerVideo(sessionId, seq));

        // 03. 답변 저장 | 분석이 이어서 시작되도록
        VideoAnswer answer = videoWriter.saveAnswer(session, seq);

        // 04. 분석 시작 | 응답을 기다리게 하지 않고 뒤에서
        videoAnalyzer.analyze(answer.getId());

        return VideoAnswerResponse.from(answer);
    }

    private void checkUploaded(String key) {
        if (!s3Reader.exists(key)) {
            throw new BusinessException(ErrorCode.VIDEO_NOT_UPLOADED);
        }
    }
}
