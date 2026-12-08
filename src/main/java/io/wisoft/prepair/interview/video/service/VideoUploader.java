package io.wisoft.prepair.interview.video.service;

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

    private static final Set<String> CONTENT_TYPES = Set.of("video/webm", "video/mp4");

    private final VideoReader videoReader;
    private final S3UrlSigner urlSigner;

    public VideoUploadResponse issue(UUID memberId, UUID sessionId, int seq, String contentType) {
        // 01. 세션 확인 | 남의 면접에 올리지 못하게
        videoReader.getSession(sessionId, memberId);

        // 02. 형식 확인 | 분석할 수 있는 영상만
        String type = checkType(contentType);

        // 03. 주소 발급 | 브라우저가 S3에 바로 올리도록
        return VideoUploadResponse.of(
                urlSigner.sign(S3Keys.answerVideo(sessionId, seq), type)
        );
    }

    private String checkType(String contentType) {
        String type = contentType.split(";", 2)[0].trim();

        if (!CONTENT_TYPES.contains(type)) {
            throw new BusinessException(ErrorCode.VIDEO_TYPE_NOT_ALLOWED);
        }

        return type;
    }
}
