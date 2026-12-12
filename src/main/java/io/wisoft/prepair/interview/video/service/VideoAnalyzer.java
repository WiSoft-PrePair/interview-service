package io.wisoft.prepair.interview.video.service;

import io.wisoft.prepair.interview.external.gemini.client.GeminiFileClient;
import io.wisoft.prepair.interview.external.gemini.dto.GeminiFile;
import io.wisoft.prepair.interview.external.storage.S3Keys;
import io.wisoft.prepair.interview.external.storage.S3Reader;
import io.wisoft.prepair.interview.video.entity.VideoAnswer;
import io.wisoft.prepair.interview.video.entity.VideoQuestion;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class VideoAnalyzer {

    private final VideoReader videoReader;
    private final VideoWriter videoWriter;
    private final S3Reader s3Reader;
    private final GeminiFileClient fileClient;

    @Async("videoAnalysisExecutor")
    public void analyzeSession(UUID sessionId) {
        try {
            // 01. 답변 조회 | 리뷰가 끝난(DONE) 답변, 세트 질문 찾기
            List<VideoAnswer> answers = videoReader.getDoneAnswers(sessionId);
            List<VideoQuestion> questions = videoReader.getQuestions(answers.getFirst().getVideoSession().getSetNo());

            // 02. 영상 업로드 | S3 영상을 Gemini Files API로 전달하고 처리 완료(ACTIVE)까지 대기
            List<GeminiFile> videos = answers.stream()
                    .map(answer -> fileClient.upload(
                            s3Reader.open(S3Keys.answerVideo(sessionId, answer.getSeq())))
                    )
                    .toList();

            // 03. 리포트 생성 |


            // 04. 결과 저장 |

        } catch (Exception e) {
            log.error("화상 리포트 생성 실패: sessionId={}", sessionId, e);
            videoWriter.failReport(sessionId);
        }
    }
}
