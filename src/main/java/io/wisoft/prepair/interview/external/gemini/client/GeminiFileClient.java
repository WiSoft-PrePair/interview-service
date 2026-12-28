package io.wisoft.prepair.interview.external.gemini.client;

import com.google.genai.Client;
import com.google.genai.errors.GenAiIOException;
import com.google.genai.errors.ServerException;
import com.google.genai.types.*;
import datadog.trace.api.Trace;
import io.wisoft.prepair.interview.common.exception.BusinessException;
import io.wisoft.prepair.interview.common.exception.ErrorCode;
import io.wisoft.prepair.interview.external.gemini.dto.GeminiFile;
import io.wisoft.prepair.interview.external.gemini.support.FullReadInputStream;
import io.wisoft.prepair.interview.external.storage.MediaStream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class GeminiFileClient {

    @Value("${external.gemini.video.max-wait}")
    private Duration maxWait;

    @Value("${external.gemini.video.poll-interval}")
    private Duration pollInterval;

    @Value("${external.gemini.video.status-timeout}")
    private Duration statusTimeout;

    private final Client videoClient;

    @Trace(
            operationName = "video.prepare",
            resourceName = "video.prepare.media_upload"
    )
    public GeminiFile upload(MediaStream mediaStream) {
        // 01. 영상 전송 | S3에서 받으면서 바로 전달
        File file = send(mediaStream);

        // 02. 처리 대기 | 구글이 처리를 끝내야 사용 가능
        waitUntilActive(file.name().orElseThrow());

        return new GeminiFile(
                file.uri().orElseThrow(),
                file.mimeType().orElseThrow()
        );
    }

    @Trace(
            operationName = "video.prepare",
            resourceName = "video.prepare.media_send"
    )
    private File send(MediaStream mediaStream) {
        UploadFileConfig config = UploadFileConfig.builder()
                .mimeType(mediaStream.type())
                .build();

        try (InputStream content = new FullReadInputStream(mediaStream.content())) {
            return videoClient.files.upload(
                    content,
                    mediaStream.size(),
                    config
            );
        } catch (IOException e) {
            throw new BusinessException(ErrorCode.GEMINI_API_ERROR, e);
        }
    }

    @Trace(
            operationName = "video.prepare",
            resourceName = "video.prepare.media_wait"
    )
    private void waitUntilActive(String name) {
        Instant deadline = Instant.now().plus(maxWait);

        while (Instant.now().isBefore(deadline)) {
            FileState.Known state = getState(name);

            if (state == FileState.Known.ACTIVE) {
                return;
            }

            if (state == FileState.Known.FAILED) {
                log.atWarn()
                        .addKeyValue("fileName", name)
                        .log("[Gemini] 영상 처리 실패");
                throw new BusinessException(ErrorCode.GEMINI_FILE_FAILED);
            }

            sleep();
        }

        log.atWarn()
                .addKeyValue("fileName", name)
                .addKeyValue("maxWait", maxWait)
                .log("[Gemini] 영상 처리 실패 | 대기 시간 초과");
        throw new BusinessException(ErrorCode.GEMINI_FILE_FAILED);
    }

    private FileState.Known getState(String name) {
        GetFileConfig config = GetFileConfig.builder()
                .httpOptions(HttpOptions.builder()
                        .timeout(Math.toIntExact(statusTimeout.toMillis()))
                        .build())
                .build();

        try {
            return videoClient.files.get(name, config)
                    .state().orElseThrow()
                    .knownEnum();
        } catch (GenAiIOException | ServerException e) {
            log.atWarn()
                    .setCause(e)
                    .addKeyValue("fileName", name)
                    .log("[Gemini] 영상 상태 확인 실패 | 다시 확인");

            return FileState.Known.PROCESSING;
        }
    }

    private void sleep() {
        try {
            Thread.sleep(pollInterval);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BusinessException(ErrorCode.GEMINI_FILE_FAILED, e);
        }
    }
}
