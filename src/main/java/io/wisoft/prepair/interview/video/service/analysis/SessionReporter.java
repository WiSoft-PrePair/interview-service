package io.wisoft.prepair.interview.video.service.analysis;

import io.awspring.cloud.sqs.annotation.SqsListener;
import io.wisoft.prepair.interview.external.openai.client.OpenAiReportClient;
import io.wisoft.prepair.interview.video.entity.VideoSession;
import io.wisoft.prepair.interview.video.entity.enums.VideoReportStatus;
import io.wisoft.prepair.interview.video.entity.vo.PreparedVideo;
import io.wisoft.prepair.interview.video.service.VideoReader;
import io.wisoft.prepair.interview.video.service.VideoWriter;
import io.wisoft.prepair.interview.external.gemini.client.GeminiGazeClient;
import io.wisoft.prepair.interview.external.openai.dto.GeneratedReport;
import io.wisoft.prepair.interview.external.openai.dto.ReportInput;
import io.wisoft.prepair.interview.video.dto.AggregatedAnswers;
import io.wisoft.prepair.interview.video.entity.VideoAnswer;
import io.wisoft.prepair.interview.video.entity.VideoQuestion;
import io.wisoft.prepair.interview.video.entity.vo.SessionReport;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class SessionReporter {

    private final VideoReader videoReader;
    private final VideoWriter videoWriter;

    private final AnswerAggregator answerAggregator;
    private final OpenAiReportClient reportClient;
    private final GeminiGazeClient gazeClient;

    @SqsListener("${spring.cloud.aws.sqs.report-queue}")
    public void report(String message) {
        UUID sessionId = UUID.fromString(message);

        try {
            // 01. 답변 조회 | 분석이 끝난(DONE) 답변 목록, 면접 세션, 세트의 질문 목록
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

            // 03. 무음 확인 | 모든 답변에 말이 없으면 평가 없이 실패 처리
            boolean allSilent = answers.stream()
                    .allMatch(answer -> answer.getReview().words().isEmpty());

            if (allSilent) {
                videoWriter.failReport(sessionId);
                log.atInfo()
                        .addKeyValue("sessionId", sessionId)
                        .addKeyValue("answers", answers.size())
                        .log("[화상 면접] 리포트 생성 생략 | 모든 답변이 무음");
                return;
            }

            // 04. 시선 분석 | 종합 평가를 기다리지 않도록 가상 스레드에서 진행
            CompletableFuture<List<Integer>> gaze = CompletableFuture.supplyAsync(
                    () -> analyzeGaze(sessionId, answers),
                    Thread::startVirtualThread
            );

            // 05. 종합 평가 | 질문과 스크립트만으로 점수·총평 생성
            GeneratedReport report = reportClient.generate(toInputs(answers, questions));

            // 06. 지표 계산 | 답변을 한 시간축으로 이어 면접 시간·말 속도·군말 계산
            AggregatedAnswers aggregated = answerAggregator.aggregate(answers);

            // 07. 결과 저장 | 리포트·지표를 세션에 저장하고 GENERATING → DONE 처리
            SessionReport sessionReport = new SessionReport(
                    report.score(),
                    report.summary(),
                    aggregated.duration(),
                    aggregated.pace(),
                    gaze.join(),
                    aggregated.fillers()
            );

            videoWriter.completeReport(sessionId, sessionReport);
            log.atInfo()
                    .addKeyValue("sessionId", sessionId)
                    .addKeyValue("answers", answers.size())
                    .log("[화상 면접] 리포트 생성 완료");

        } catch (Exception e) {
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

        if (videoWriter.failReport(sessionId)) {
            log.atError()
                    .addKeyValue("sessionId", sessionId)
                    .log("[화상 면접] 리포트 생성 최종 실패 | 재시도 소진");
        }
    }

    private List<Integer> analyzeGaze(UUID sessionId, List<VideoAnswer> answers) {
        List<PreparedVideo> videos = answers.stream()
                .map(VideoAnswer::getVideo)
                .filter(Objects::nonNull)
                .toList();

        try {
            return gazeClient.analyze(videos);
        } catch (Exception e) {
            log.atWarn()
                    .setCause(e)
                    .addKeyValue("sessionId", sessionId)
                    .log("[화상 면접] 시선 분석 실패 | 해당 항목 제외");

            return null;
        }
    }

    private List<ReportInput> toInputs(List<VideoAnswer> answers, List<VideoQuestion> questions) {
        Map<Integer, String> questionBySeq = questions.stream()
                .collect(Collectors.toMap(
                        VideoQuestion::getSeq,
                        VideoQuestion::getQuestion)
                );

        return answers.stream()
                .map(answer -> new ReportInput(
                        answer.getSeq(),
                        questionBySeq.get(answer.getSeq()),
                        answer.getReview().transcript()
                ))
                .toList();
    }
}
