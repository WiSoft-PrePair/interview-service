package io.wisoft.prepair.interview.video.service.analysis;

import io.wisoft.prepair.interview.video.service.VideoReader;
import io.wisoft.prepair.interview.video.service.VideoWriter;
import io.wisoft.prepair.interview.external.gemini.client.GeminiSttClient;
import io.wisoft.prepair.interview.external.gemini.dto.GeneratedTranscript;
import io.wisoft.prepair.interview.external.openai.client.OpenAiFillerClient;
import io.wisoft.prepair.interview.external.openai.client.OpenAiVideoFeedbackClient;
import io.wisoft.prepair.interview.external.openai.dto.GeneratedFillers;
import io.wisoft.prepair.interview.external.openai.dto.GeneratedVideoFeedback;
import io.wisoft.prepair.interview.external.storage.MediaFile;
import io.wisoft.prepair.interview.external.storage.S3Keys;
import io.wisoft.prepair.interview.external.storage.S3Reader;
import io.wisoft.prepair.interview.video.entity.VideoAnswer;
import io.wisoft.prepair.interview.video.entity.vo.AnswerReview;
import io.wisoft.prepair.interview.video.entity.VideoQuestion;
import io.wisoft.prepair.interview.video.entity.vo.AnswerWord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class AnswerReviewer {

    private static final String SILENT_GUIDE = "답변 음성을 분석할 수 없어 피드백을 만들지 못했어요.";

    private final VideoReader videoReader;
    private final VideoWriter videoWriter;
    private final S3Reader s3Reader;

    private final GeminiSttClient sttClient;
    private final OpenAiVideoFeedbackClient feedbackClient;
    private final OpenAiFillerClient fillerClient;

    @Async("answerReviewExecutor")
    public void review(UUID answerId) {
        try {
            // 01. 답변·질문 조회 | 프롬프트에 넣을 질문 문장 확보
            VideoAnswer answer = videoReader.getAnswer(answerId);
            VideoQuestion question = videoReader.getQuestion(answer.getVideoSession().getSetNo(), answer.getSeq());

            // 02. 음성 읽기 | STT가 S3에 접근할 수 없어 서버가 받아서 전달
            MediaFile audio = s3Reader.read(S3Keys.answerAudio(answer.getVideoSession().getId(), answer.getSeq()));

            // 03. STT | 음성을 스크립트와 단어별 시각으로 변환
            GeneratedTranscript stt = sttClient.transcribe(audio);

            // 04. 무음 확인 | 말이 없으면 평가 없이 안내만 저장
            if (stt.words().isEmpty()) {
                videoWriter.completeAnswer(
                        answerId,
                        new AnswerReview("", List.of(), List.of(), SILENT_GUIDE, null)
                );
                return;
            }

            // 05. 질의응답 평가 | 질문과 스크립트로 가이드·개선 답변 생성
            GeneratedVideoFeedback feedback = feedbackClient.generate(question.getQuestion(), stt.transcript());

            // 06. 군말 판별 | 번호 붙인 단어 중 군말 단어 번호 추출
            List<String> words = stt.words().stream()
                    .map(GeneratedTranscript.Word::word)
                    .toList();

            GeneratedFillers fillers = fillerClient.generate(words);

            // 07. 결과 저장 | 스크립트·단어별 시각·평가·군말 번호를 저장하고 DONE 처리
            videoWriter.completeAnswer(answerId, toReview(stt, feedback, fillers));

        } catch (Exception e) {
            log.error("[화상 면접] 답변 리뷰 실패: answerId={}", answerId, e);
            videoWriter.failAnswer(answerId);
        }
    }

    private AnswerReview toReview(GeneratedTranscript stt, GeneratedVideoFeedback feedback, GeneratedFillers fillers) {
        List<AnswerWord> words = stt.words().stream()
                .map(word -> new AnswerWord(word.word(), word.start(), word.end()))
                .toList();

        return new AnswerReview(
                stt.transcript(),
                words,
                fillers.indexes(),
                feedback.guide().strip(),
                feedback.improvedAnswer().strip()
        );
    }
}
