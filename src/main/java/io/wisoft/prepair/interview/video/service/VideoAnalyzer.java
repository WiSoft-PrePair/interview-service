package io.wisoft.prepair.interview.video.service;

import io.wisoft.prepair.interview.external.gemini.client.GeminiVideoClient;
import io.wisoft.prepair.interview.external.gemini.dto.GeneratedVideoFeedback;
import io.wisoft.prepair.interview.external.gemini.support.VideoFeedbackConverter;
import io.wisoft.prepair.interview.external.storage.S3Keys;
import io.wisoft.prepair.interview.external.storage.S3Reader;
import io.wisoft.prepair.interview.external.storage.VideoFile;
import io.wisoft.prepair.interview.video.entity.VideoAnswer;
import io.wisoft.prepair.interview.video.entity.VideoQuestion;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class VideoAnalyzer {

    private final VideoFeedbackConverter feedbackConverter;
    private final GeminiVideoClient videoClient;
    private final VideoReader videoReader;
    private final VideoWriter videoWriter;
    private final S3Reader s3Reader;

    @Async("videoAnalysisExecutor")
    public void analyze(UUID answerId) {
        try {
            // 01. 답변·질문 조회 | 프롬프트에 질문 문장이 필요해서
            VideoAnswer answer = videoReader.getAnswer(answerId);
            VideoQuestion question = videoReader.getQuestion(answer.getVideoSession().getSetNo(), answer.getSeq());

            // 02. 영상 읽기 | Gemini가 S3에 접근하지 못해서 서버가 받아서 넘김
            VideoFile video = s3Reader.read(
                    S3Keys.answerVideo(answer.getVideoSession().getId(), answer.getSeq())
            );

            // 03. 영상 분석 | 영상과 질문을 함께 보내 JSON 피드백을 받음
            GeneratedVideoFeedback feedback = videoClient.generate(video, question.getQuestion());

            // 04. 결과 저장 | 피드백과 함께 DONE으로
            videoWriter.complete(answerId, feedbackConverter.convert(feedback));

        } catch (Exception e) {
            log.error("화상 답변 분석 실패: answerId={}", answerId, e);
            videoWriter.markFailed(answerId);
        }
    }
}
