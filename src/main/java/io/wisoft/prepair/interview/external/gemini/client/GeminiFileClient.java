package io.wisoft.prepair.interview.external.gemini.client;

import com.google.genai.Client;
import com.google.genai.types.*;
import io.wisoft.prepair.interview.common.exception.BusinessException;
import io.wisoft.prepair.interview.common.exception.ErrorCode;
import io.wisoft.prepair.interview.external.gemini.dto.GeminiFile;
import io.wisoft.prepair.interview.external.gemini.support.FullReadInputStream;
import io.wisoft.prepair.interview.external.storage.MediaStream;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;

@Component
@RequiredArgsConstructor
public class GeminiFileClient {

    @Value("${external.gemini.video.max-polls}")
    private int maxPolls;

    @Value("${external.gemini.video.poll-interval}")
    private Duration pollInterval;

    @Value("${external.gemini.video.status-timeout}")
    private Duration statusTimeout;

    @Value("${external.gemini.video.upload-timeout}")
    private Duration uploadTimeout;

    private final Client client;

    public GeminiFile upload(MediaStream mediaStream) {
        File file = send(mediaStream);
        String name = file.name().orElseThrow();

        GetFileConfig config = GetFileConfig.builder()
                .httpOptions(HttpOptions.builder()
                        .timeout(Math.toIntExact(statusTimeout.toMillis()))
                        .build())
                .build();


        for (int i = 0; i < maxPolls; i++) {
            file = client.files.get(name, config);
            FileState.Known state = file.state().orElseThrow().knownEnum();

            if (state == FileState.Known.ACTIVE) {
                return new GeminiFile(
                        name,
                        file.uri().orElseThrow(),
                        file.mimeType().orElseThrow()
                );
            }

            if (state == FileState.Known.FAILED) {
                break;
            }

            sleep();
        }

        throw new BusinessException(ErrorCode.GEMINI_FILE_FAILED);
    }

    private File send(MediaStream mediaStream) {
        UploadFileConfig config = UploadFileConfig.builder()
                .httpOptions(HttpOptions.builder()
                        .timeout(Math.toIntExact(uploadTimeout.toMillis()))
                        .build())
                .mimeType(mediaStream.type())
                .build();

        try (InputStream content = new FullReadInputStream(mediaStream.content())) {
            return client.files.upload(content, mediaStream.size(), config);
        } catch (IOException e) {
            throw new BusinessException(ErrorCode.GEMINI_API_ERROR, e);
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
