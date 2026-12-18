package io.wisoft.prepair.interview.video.service.analysis;

import io.wisoft.prepair.interview.video.service.VideoReader;
import io.wisoft.prepair.interview.video.service.VideoWriter;
import io.wisoft.prepair.interview.external.gemini.client.GeminiFileClient;
import io.wisoft.prepair.interview.external.gemini.client.GeminiVideoClient;
import io.wisoft.prepair.interview.external.gemini.dto.GeminiFile;
import io.wisoft.prepair.interview.external.gemini.dto.GeneratedReport;
import io.wisoft.prepair.interview.external.gemini.dto.ReportInput;
import io.wisoft.prepair.interview.external.storage.S3Keys;
import io.wisoft.prepair.interview.external.storage.S3Reader;
import io.wisoft.prepair.interview.video.dto.AggregatedAnswers;
import io.wisoft.prepair.interview.video.entity.VideoAnswer;
import io.wisoft.prepair.interview.video.entity.VideoQuestion;
import io.wisoft.prepair.interview.video.entity.vo.SessionReport;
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
public class SessionReporter {

    private final S3Reader s3Reader;
    private final VideoReader videoReader;
    private final VideoWriter videoWriter;
    private final AnswerAggregator answerAggregator;

    private final GeminiFileClient fileClient;
    private final GeminiVideoClient videoClient;

    @Async("sessionReportExecutor")
    public void report(UUID sessionId) {
        try {
            // 01. 답변 조회 | 리뷰가 끝난(DONE) 답변, 세트 질문 찾기
            List<VideoAnswer> answers = videoReader.getReviewedAnswers(sessionId);
            List<VideoQuestion> questions = videoReader.getQuestions(answers.getFirst().getVideoSession().getSetNo());

            // 02. 영상 업로드 | S3 영상을 Gemini Files API로 전달하고 처리 완료(ACTIVE)까지 대기
            List<GeminiFile> videos = answers.stream()
                    .map(answer -> fileClient.upload(
                            s3Reader.open(S3Keys.answerVideo(sessionId, answer.getSeq())))
                    )
                    .toList();

            // 03. 입력 구성 | 답변마다 질문·스크립트·영상을 하나로 묶음
            List<ReportInput> inputs = toInputs(answers, questions, videos);

            // 04. 리포트 생성 | Gemini 1회 호출로 시선·점수·총평 생성
            GeneratedReport report = videoClient.generate(inputs);

            // 05. 지표 계산 | 답변을 한 시간축으로 이어 면접 시간·말 속도·군말 계산
            AggregatedAnswers aggregated = answerAggregator.aggregate(answers);

            // 06. 결과 저장 | 리포트·지표를 세션에 저장하고 GENERATING → DONE 처리
            SessionReport sessionReport = new SessionReport(
                    report.score(),
                    report.summary(),
                    aggregated.duration(),
                    aggregated.pace(),
                    report.gaze(),
                    aggregated.fillers()
            );

            videoWriter.completeReport(sessionId, sessionReport);

        } catch (Exception e) {
            log.error("[화상 면접] 리포트 생성 실패: sessionId={}", sessionId, e);
            videoWriter.failReport(sessionId);
        }
    }

    private List<ReportInput> toInputs(List<VideoAnswer> answers, List<VideoQuestion> questions, List<GeminiFile> videos) {
        Map<Integer, String> questionBySeq = questions.stream()
                .collect(Collectors.toMap(VideoQuestion::getSeq, VideoQuestion::getQuestion));

        List<ReportInput> inputs = new ArrayList<>();

        for (int i = 0; i < answers.size(); i++) {
            VideoAnswer answer = answers.get(i);

            inputs.add(new ReportInput(
                    questionBySeq.get(answer.getSeq()),
                    answer.getReview().transcript(),
                    videos.get(i)
            ));
        }

        return inputs;
    }
}
