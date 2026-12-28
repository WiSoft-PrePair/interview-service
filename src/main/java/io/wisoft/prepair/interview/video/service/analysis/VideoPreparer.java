package io.wisoft.prepair.interview.video.service.analysis;

import io.awspring.cloud.sqs.annotation.SqsListener;
import io.wisoft.prepair.interview.external.gemini.client.GeminiFileClient;
import io.wisoft.prepair.interview.external.gemini.dto.GeminiFile;
import io.wisoft.prepair.interview.external.storage.S3Keys;
import io.wisoft.prepair.interview.external.storage.S3Reader;
import io.wisoft.prepair.interview.video.entity.VideoAnswer;
import io.wisoft.prepair.interview.video.entity.enums.VideoPrepareStatus;
import io.wisoft.prepair.interview.video.entity.vo.PreparedVideo;
import io.wisoft.prepair.interview.video.service.VideoReader;
import io.wisoft.prepair.interview.video.service.VideoWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class VideoPreparer {

    private final VideoWriter videoWriter;
    private final VideoReader videoReader;

    private final GeminiFileClient fileClient;
    private final S3Reader s3Reader;

    @SqsListener("${spring.cloud.aws.sqs.prepare-queue}")
    public void prepare(String message) {
        UUID answerId = UUID.fromString(message);

        try {
            // 01. 조회 | 준비 상태와 S3 영상 경로(세션 ID·순번)를 확인할 답변
            VideoAnswer answer = videoReader.getAnswer(answerId);
            UUID sessionId = answer.getVideoSession().getId();

            // 02. 중복 확인 | 같은 메시지가 와도 PENDING이 아니면 로그 남기고 건너뜀
            if (answer.getPrepareStatus() != VideoPrepareStatus.PENDING) {
                log.atInfo()
                        .addKeyValue("answerId", answerId)
                        .addKeyValue("sessionId", sessionId)
                        .addKeyValue("prepareStatus", answer.getPrepareStatus())
                        .log("[화상 면접] 영상 준비 생략 | 이미 처리된 영상");
                return;
            }

            // 03. 영상 업로드 | S3 영상을 Gemini Files API로 전달하고 처리 완료(ACTIVE)까지 대기
            GeminiFile file = fileClient.upload(
                    s3Reader.open(S3Keys.answerVideo(sessionId, answer.getSeq()))
            );

            // 04. 결과 저장 | 리포트에서 꺼내 쓰도록 영상 주소를 답변에 저장하고 DONE 처리
            videoWriter.completeVideo(answerId, new PreparedVideo(file.uri(), file.mimeType()));
            log.atInfo()
                    .addKeyValue("answerId", answerId)
                    .addKeyValue("sessionId", sessionId)
                    .log("[화상 면접] 영상 준비 완료");

        } catch (Exception e) {
            log.atWarn()
                    .setCause(e)
                    .addKeyValue("answerId", answerId)
                    .log("[화상 면접] 영상 준비 실패");
            throw e;
        }
    }

    @SqsListener("${spring.cloud.aws.sqs.prepare-dlq}")
    public void fail(String message) {
        UUID answerId = UUID.fromString(message);

        if (videoWriter.failVideo(answerId)) {
            log.atError()
                    .addKeyValue("answerId", answerId)
                    .log("[화상 면접] 영상 준비 최종 실패 | 재시도 소진");
        }
    }
}
