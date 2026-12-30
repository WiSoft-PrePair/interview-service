package io.wisoft.prepair.interview.answer.service;

import io.wisoft.prepair.interview.answer.dto.response.AnswerDetail;
import io.wisoft.prepair.interview.answer.dto.response.FeedbackEvent;
import io.wisoft.prepair.interview.answer.entity.Answer;
import io.wisoft.prepair.interview.answer.entity.Feedback;
import io.wisoft.prepair.interview.external.openai.client.OpenAiTextFeedbackClient;
import io.wisoft.prepair.interview.external.openai.support.FeedbackConverter;
import io.wisoft.prepair.interview.question.entity.Question;
import io.wisoft.prepair.interview.question.service.QuestionReader;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AnswerSubmitter {

    private final OpenAiTextFeedbackClient feedbackClient;
    private final FeedbackConverter feedbackConverter;

    private final QuestionReader questionReader;
    private final AnswerWriter answerWriter;

    public Flux<FeedbackEvent> submit(UUID questionId, UUID memberId, String answer) {
        // 01. 질문 조회 | 본인 질문만, 실패하면 스트림 시작 전 4xx
        Question question = questionReader.getQuestion(questionId, memberId);

        return Flux.defer(() -> {
            // 02. 피드백 생성 | 조각은 바로 보내고 버퍼에 쌓음
            StringBuilder buffer = new StringBuilder();

            Flux<FeedbackEvent> chunks = feedbackClient
                    .generate(question.getQuestionTag(), question.getQuestion(), answer)
                    .doOnNext(buffer::append)
                    .map(FeedbackEvent.Chunk::new);

            // 03. 저장 | 다 받으면 변환·저장, DB 작업은 블로킹 전용 스레드에서
            Mono<FeedbackEvent> done = Mono
                    .<FeedbackEvent>fromCallable(() -> {
                        Feedback feedback = feedbackConverter.convert(answer, buffer.toString());
                        Answer result = answerWriter.save(question, answer, feedback);

                        return new FeedbackEvent.Done(AnswerDetail.from(result));
                    })
                    .subscribeOn(Schedulers.boundedElastic());

            // 04. 연결 | 조각을 다 보낸 뒤 완료 이벤트
            return chunks.concatWith(done);
        });
    }
}
