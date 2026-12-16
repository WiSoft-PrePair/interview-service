package io.wisoft.prepair.interview.video.service.progress;

import io.wisoft.prepair.interview.video.service.VideoReader;
import io.wisoft.prepair.interview.common.exception.BusinessException;
import io.wisoft.prepair.interview.common.exception.ErrorCode;
import io.wisoft.prepair.interview.external.storage.S3Keys;
import io.wisoft.prepair.interview.external.storage.S3UrlSigner;
import io.wisoft.prepair.interview.video.dto.response.VideoUploadResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class VideoUploader {

    private static final Set<String> AUDIO_TYPES = Set.of("audio/webm", "audio/mp4");
    private static final Set<String> VIDEO_TYPES = Set.of("video/webm", "video/mp4");

    private final VideoReader videoReader;
    private final S3UrlSigner urlSigner;

    public VideoUploadResponse issueUploadUrl(UUID memberId, UUID sessionId, int seq, String audioType, String videoType) {
        // 01. 세션 검증 | 회원의 세션 소유권과 면접 진행 상태 확인
        videoReader.validateActiveSession(memberId, sessionId);

        // 02. 형식 확인 | 분석 가능한 음성·영상 형식만 허용
        String audio = checkType(audioType, AUDIO_TYPES, ErrorCode.AUDIO_TYPE_NOT_ALLOWED);
        String video = checkType(videoType, VIDEO_TYPES, ErrorCode.VIDEO_TYPE_NOT_ALLOWED);

        // 03. 주소 발급 | 브라우저가 S3에 직접 올리도록 서명 주소 발급
        return VideoUploadResponse.of(
                urlSigner.sign(S3Keys.answerAudio(sessionId, seq), audio),
                urlSigner.sign(S3Keys.answerVideo(sessionId, seq), video)
        );
    }

    private String checkType(String contentType, Set<String> allowed, ErrorCode errorCode) {
        String type = contentType.split(";", 2)[0].trim();

        if (!allowed.contains(type)) {
            throw new BusinessException(errorCode);
        }

        return type;
    }
}
