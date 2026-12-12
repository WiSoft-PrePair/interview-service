package io.wisoft.prepair.interview.video.service;

import io.wisoft.prepair.interview.external.gemini.client.GeminiFileClient;
import io.wisoft.prepair.interview.external.gemini.client.GeminiVideoClient;
import io.wisoft.prepair.interview.external.gemini.dto.GeminiFile;
import io.wisoft.prepair.interview.external.gemini.dto.GeneratedVideoReport;
import io.wisoft.prepair.interview.external.gemini.dto.VideoAnalysisInput;
import io.wisoft.prepair.interview.external.storage.S3Keys;
import io.wisoft.prepair.interview.external.storage.S3Reader;
import io.wisoft.prepair.interview.video.entity.VideoAnswer;
import io.wisoft.prepair.interview.video.entity.VideoQuestion;
import io.wisoft.prepair.interview.video.entity.VideoReport;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class VideoAnalyzer {

    private final VideoReader videoReader;
    private final VideoWriter videoWriter;
    private final S3Reader s3Reader;

    private final GeminiFileClient fileClient;
    private final GeminiVideoClient videoClient;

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

            // 03. 입력 구성 | 답변마다 질문·스크립트·평가·영상을 하나로 묶음
            List<VideoAnalysisInput> inputs = toInputs(answers, questions, videos);

            // 04. 리포트 생성 | Gemini 1회 호출로 시선·점수·총평 생성
            GeneratedVideoReport report = videoClient.generate(inputs);

            // 05. 결과 저장 | 리포트를 세션에 저장하고 GENERATING → DONE 처리
            VideoReport videoReport = new VideoReport(report.gaze(), report.gazeComment(), report.score(), report.summary());
            videoWriter.completeReport(sessionId, videoReport);

        } catch (Exception e) {
            log.error("화상 리포트 생성 실패: sessionId={}", sessionId, e);
            videoWriter.failReport(sessionId);
        }
    }

    private List<VideoAnalysisInput> toInputs(
            List<VideoAnswer> answers, List<VideoQuestion> questions, List<GeminiFile> videos
    ) {
        Map<Integer, String> questionBySeq = questions.stream()
                .collect(Collectors.toMap(VideoQuestion::getSeq, VideoQuestion::getQuestion));

        List<VideoAnalysisInput> inputs = new ArrayList<>();

        for (int i = 0; i < answers.size(); i++) {
            VideoAnswer answer = answers.get(i);

            inputs.add(new VideoAnalysisInput(
                    questionBySeq.get(answer.getSeq()),
                    answer.getFeedback().transcript(),
                    answer.getFeedback().guide(),
                    videos.get(i)
            ));
        }

        return inputs;
    }
}
