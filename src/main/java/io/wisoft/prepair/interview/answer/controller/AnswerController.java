package io.wisoft.prepair.interview.answer.controller;

import io.wisoft.prepair.interview.answer.dto.request.AnswerRequest;
import io.wisoft.prepair.interview.answer.dto.response.AnswerDetail;
import io.wisoft.prepair.interview.answer.dto.response.FeedbackEvent;
import io.wisoft.prepair.interview.answer.service.AnswerService;
import io.wisoft.prepair.interview.answer.service.AnswerSubmitter;
import io.wisoft.prepair.interview.common.exception.BusinessException;
import io.wisoft.prepair.interview.common.exception.ErrorCode;
import io.wisoft.prepair.interview.common.exception.ErrorResponse;
import io.wisoft.prepair.interview.common.response.ApiResponse;
import jakarta.validation.Valid;

import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/interviews")
public class AnswerController {

    private final AnswerService answerService;
    private final AnswerSubmitter answerSubmitter;

    @GetMapping("/questions/{questionId}/answers")
    public ResponseEntity<ApiResponse<List<AnswerDetail>>> getAnswers(
            @RequestHeader("X-User-Id") UUID memberId,
            @PathVariable UUID questionId
    ) {
        List<AnswerDetail> data = answerService.getAnswers(questionId, memberId);
        ApiResponse<List<AnswerDetail>> response = ApiResponse.of(data, "답변 기록을 조회했습니다.");
        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/questions/{questionId}/answers/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<?>> submitAnswer(
            @RequestHeader("X-User-Id") UUID memberId,
            @PathVariable UUID questionId,
            @Valid @RequestBody AnswerRequest request
    ) {
        return answerSubmitter.submit(questionId, memberId, request.answer())
                .<ServerSentEvent<?>>map(this::toEvent)
                .onErrorResume(e -> Mono.just(toError(e, questionId)));
    }

    private ServerSentEvent<?> toEvent(FeedbackEvent event) {
        return switch (event) {
            case FeedbackEvent.Chunk chunk -> ServerSentEvent
                    .builder(chunk)
                    .event("chunk")
                    .build();

            case FeedbackEvent.Done done -> ServerSentEvent
                    .builder(ApiResponse.of(done.answer(), "답변을 제출했습니다."))
                    .event("done")
                    .build();
        };
    }

    private ServerSentEvent<ErrorResponse> toError(Throwable e, UUID questionId) {
        ErrorCode code = e instanceof BusinessException be
                ? be.getErrorCode()
                : ErrorCode.INTERNAL_ERROR;

        log.atError()
                .setCause(e)
                .addKeyValue("code", code.name())
                .addKeyValue("questionId", questionId)
                .log("[텍스트 면접] 피드백 스트림 실패");

        return ServerSentEvent
                .builder(ErrorResponse.of(code))
                .event("error")
                .build();
    }
}
