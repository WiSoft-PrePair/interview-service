package io.wisoft.prepair.interview.external.storage;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.time.Duration;

@Component
@RequiredArgsConstructor
public class S3UrlSigner {

    private static final Duration EXPIRY = Duration.ofMinutes(10);

    private final S3Presigner presigner;

    @Value("${aws.s3.bucket}")
    private String bucket;

    public String sign(String key, String type) {
        PutObjectRequest object = PutObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .contentType(type)
                .build();

        PutObjectPresignRequest request = PutObjectPresignRequest.builder()
                .signatureDuration(EXPIRY)
                .putObjectRequest(object)
                .build();

        return presigner.presignPutObject(request).url().toString();
    }
}
