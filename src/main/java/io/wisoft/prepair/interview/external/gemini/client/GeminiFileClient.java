package io.wisoft.prepair.interview.external.gemini.client;

import com.google.genai.Client;
import com.google.genai.types.File;
import com.google.genai.types.FileState;
import com.google.genai.types.UploadFileConfig;
import io.wisoft.prepair.interview.common.exception.BusinessException;
import io.wisoft.prepair.interview.common.exception.ErrorCode;
import io.wisoft.prepair.interview.external.gemini.dto.GeminiFile;
import io.wisoft.prepair.interview.external.gemini.support.FullReadInputStream;
import io.wisoft.prepair.interview.external.storage.MediaStream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;

@Component
@RequiredArgsConstructor
public class GeminiFileClient {

    private static final int MAX_POLLS = 24;
    private static final long POLL_INTERVAL_MS = 5_000;

    private final Client client;

    public GeminiFile upload(MediaStream mediaStream) {
        File file = send(mediaStream);
        String name = file.name().orElseThrow();

        for (int i = 0; i < MAX_POLLS; i++) {
            file = client.files.get(name, null);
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
            Thread.sleep(POLL_INTERVAL_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BusinessException(ErrorCode.GEMINI_FILE_FAILED, e);
        }
    }
}
