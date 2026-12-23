package io.wisoft.prepair.interview.video.service.analysis;

import datadog.trace.api.Trace;
import io.awspring.cloud.sqs.annotation.SqsListener;
import io.wisoft.prepair.interview.video.entity.VideoSession;
import io.wisoft.prepair.interview.video.entity.enums.VideoReportStatus;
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

    @SqsListener("${spring.cloud.aws.sqs.report-queue}")
    public void report(String message) {
        UUID sessionId = UUID.fromString(message);

        try {
            // 01. 답변 조회 | 리뷰가 끝난(DONE) 답변, 세트 질문 찾기
            List<VideoAnswer> answers = videoReader.getReviewedAnswers(sessionId);
            VideoSession session = answers.getFirst().getVideoSession();
            List<VideoQuestion> questions = videoReader.getQuestions(session.getSetNo());

            // 02. 중복 확인 | 같은 메시지가 와도 GENERATING이 아니면 건너뜀
            if (session.getReportStatus() != VideoReportStatus.GENERATING) {
                log.atInfo()
                        .addKeyValue("sessionId", sessionId)
                        .addKeyValue("reportStatus", session.getReportStatus())
                        .log("[화상 면접] 리포트 생성 생략 | 이미 처리된 리포트");
                return;
            }

            // 03. 영상 업로드 | S3 영상을 Gemini Files API로 전달하고 처리 완료(ACTIVE)까지 대기
            List<GeminiFile> videos = prepareVideos(sessionId, answers);

            // 04. 입력 구성 | 답변마다 질문·스크립트·영상을 하나로 묶음
            List<ReportInput> inputs = toInputs(answers, questions, videos);

            // 05. 리포트 생성 | Gemini 1회 호출로 시선·점수·총평 생성
            GeneratedReport report = videoClient.generate(inputs);

            // 06. 지표 계산 | 답변을 한 시간축으로 이어 면접 시간·말 속도·군말 계산
            AggregatedAnswers aggregated = answerAggregator.aggregate(answers);

            // 07. 결과 저장 | 리포트·지표를 세션에 저장하고 GENERATING → DONE 처리
            SessionReport sessionReport = new SessionReport(
                    report.score(),
                    report.summary(),
                    aggregated.duration(),
                    aggregated.pace(),
                    report.gaze(),
                    aggregated.fillers()
            );

            videoWriter.completeReport(sessionId, sessionReport);
            log.atInfo()
                    .addKeyValue("sessionId", sessionId)
                    .addKeyValue("answers", answers.size())
                    .log("[화상 면접] 리포트 생성 완료");

        } catch (Exception e) {
            // 08. 실패 | 예외를 다시 던져 SQS가 재시도하고, 3번 실패하면 DLQ로 보냄
            log.atWarn()
                    .setCause(e)
                    .addKeyValue("sessionId", sessionId)
                    .log("[화상 면접] 리포트 생성 실패");
            throw e;
        }
    }

    @SqsListener("${spring.cloud.aws.sqs.report-dlq}")
    public void fail(String message) {
        UUID sessionId = UUID.fromString(message);

        if (!videoWriter.failReport(sessionId)) {
            return;
        }

        log.atError()
                .addKeyValue("sessionId", sessionId)
                .log("[화상 면접] 리포트 생성 최종 실패 | 재시도 소진");
    }

    @Trace(
            operationName = "video.report",
            resourceName = "video.report.media_prepare"
    )
    private List<GeminiFile> prepareVideos(UUID sessionId, List<VideoAnswer> answers) {
        return answers.stream()
                .map(answer -> fileClient.upload(
                        s3Reader.open(S3Keys.answerVideo(sessionId, answer.getSeq())))
                )
                .toList();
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
