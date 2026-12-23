package io.wisoft.prepair.interview.external.storage;

import datadog.trace.api.Trace;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.time.Duration;

@Component
@RequiredArgsConstructor
public class S3Reader {

    private static final long MAX_BYTES = 30L * 1024 * 1024;

    private final S3Client s3Client;

    @Value("${aws.s3.bucket}")
    private String bucket;

    @Value("${aws.s3.head-timeout}")
    private Duration headTimeout;

    @Value("${aws.s3.audio-timeout}")
    private Duration audioTimeout;

    @Value("${aws.s3.video-timeout}")
    private Duration videoTimeout;

    public boolean exists(String key) {
        try {
            head(key);
            return true;
        } catch (NoSuchKeyException e) {
            return false;
        }
    }

    @Trace(
            operationName = "video.answer",
            resourceName = "video.answer.audio_download"
    )
    public MediaFile read(String key) {
        HeadObjectResponse head = head(key);

        if (head.contentLength() > MAX_BYTES) {
            throw new IllegalStateException("파일 크기 초과: key=" + key + ", bytes=" + head.contentLength());
        }

        byte[] bytes = s3Client.getObjectAsBytes(GetObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .overrideConfiguration(config -> config.apiCallTimeout(audioTimeout))
                .build()).asByteArrayUnsafe();

        return new MediaFile(bytes, head.contentType());
    }

    private HeadObjectResponse head(String key) {
        return s3Client.headObject(HeadObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .overrideConfiguration(config -> config.apiCallTimeout(headTimeout))
                .build());
    }

    public MediaStream open(String key) {
        ResponseInputStream<GetObjectResponse> content = s3Client.getObject(GetObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .overrideConfiguration(config -> config.apiCallTimeout(videoTimeout))
                .build());

        GetObjectResponse response = content.response();
        return new MediaStream(content, response.contentLength(), response.contentType());
    }
}
