package io.wisoft.prepair.interview.external.storage;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;

@Component
@RequiredArgsConstructor
public class S3Reader {

    private static final long MAX_VIDEO_BYTES = 75L * 1024 * 1024;

    private final S3Client s3Client;

    @Value("${aws.s3.bucket}")
    private String bucket;

    public boolean exists(String key) {
        try {
            head(key);
            return true;
        } catch (NoSuchKeyException e) {
            return false;
        }
    }

    public VideoFile read(String key) {
        HeadObjectResponse head = head(key);

        if (head.contentLength() > MAX_VIDEO_BYTES) {
            throw new IllegalStateException("영상 크기 초과: key=" + key + ", bytes=" + head.contentLength());
        }

        byte[] bytes = s3Client.getObjectAsBytes(GetObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .build()).asByteArrayUnsafe();

        return new VideoFile(bytes, head.contentType());
    }

    private HeadObjectResponse head(String key) {
        return s3Client.headObject(HeadObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .build());
    }
}
