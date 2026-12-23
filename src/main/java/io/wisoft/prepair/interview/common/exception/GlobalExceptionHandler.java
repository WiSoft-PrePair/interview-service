package io.wisoft.prepair.interview.common.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(
            BusinessException e,
            HttpServletRequest request
    ) {
        ErrorCode errorCode = e.getErrorCode();

        if (errorCode.getHttpStatus().is5xxServerError()) {
            log.atError()
                    .setCause(e)
                    .addKeyValue("code", errorCode.name())
                    .addKeyValue("method", request.getMethod())
                    .addKeyValue("uri", request.getRequestURI())
                    .log("[요청] 비즈니스 처리 실패");
        } else {
            log.atDebug()
                    .addKeyValue("code", errorCode.name())
                    .addKeyValue("httpStatus", errorCode.getHttpStatus().value())
                    .addKeyValue("method", request.getMethod())
                    .addKeyValue("uri", request.getRequestURI())
                    .log("[요청] 비즈니스 요청 거부");
        }

        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(ErrorResponse.of(errorCode));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResourceFound(NoResourceFoundException e) {
        log.atDebug()
                .addKeyValue("path", e.getResourcePath())
                .log("[요청] 존재하지 않는 경로 요청");
        return ResponseEntity
                .status(ErrorCode.RESOURCE_NOT_FOUND.getHttpStatus())
                .body(ErrorResponse.of(ErrorCode.RESOURCE_NOT_FOUND));
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorResponse> handleHandlerMethodValidationException(HandlerMethodValidationException e) {
        List<ErrorDetail> details = e.getAllErrors().stream()
                .map(error -> new ErrorDetail(
                        error instanceof FieldError fieldError ? fieldError.getField() : null,
                        error.getDefaultMessage()))
                .toList();
        log.atDebug()
                .addKeyValue("errorCount", details.size())
                .log("[요청] 요청 파라미터 검증 실패");

        return ResponseEntity
                .status(ErrorCode.INVALID_INPUT.getHttpStatus())
                .body(ErrorResponse.of(ErrorCode.INVALID_INPUT, details));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        List<ErrorDetail> details = e.getBindingResult().getFieldErrors().stream()
                .map(error -> new ErrorDetail(
                        error.getField(),
                        error.isBindingFailure() ? "올바르지 않은 값입니다." : error.getDefaultMessage()))
                .toList();
        log.atDebug()
                .addKeyValue("errorCount", details.size())
                .log("[요청] 요청 본문 검증 실패");

        return ResponseEntity
                .status(ErrorCode.INVALID_INPUT.getHttpStatus())
                .body(ErrorResponse.of(ErrorCode.INVALID_INPUT, details));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentTypeMismatch(MethodArgumentTypeMismatchException e) {
        log.atDebug()
                .addKeyValue("parameter", e.getName())
                .log("[요청] 요청 값 타입 불일치");
        return ResponseEntity
                .status(ErrorCode.INVALID_PATH_VARIABLE.getHttpStatus())
                .body(ErrorResponse.of(ErrorCode.INVALID_PATH_VARIABLE));
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ErrorResponse> handleMissingRequestHeader(MissingRequestHeaderException e) {
        log.atDebug()
                .addKeyValue("header", e.getHeaderName())
                .log("[요청] 필수 헤더 누락");
        return ResponseEntity
                .status(ErrorCode.MISSING_REQUEST_HEADER.getHttpStatus())
                .body(ErrorResponse.of(ErrorCode.MISSING_REQUEST_HEADER));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadable(HttpMessageNotReadableException e) {
        log.atDebug().log("[요청] JSON 요청 본문 파싱 실패");
        return ResponseEntity
                .status(ErrorCode.INVALID_JSON_FORMAT.getHttpStatus())
                .body(ErrorResponse.of(ErrorCode.INVALID_JSON_FORMAT));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotAllowed(HttpRequestMethodNotSupportedException e) {
        log.atDebug()
                .addKeyValue("method", e.getMethod())
                .log("[요청] 지원하지 않는 HTTP 메서드");
        return ResponseEntity
                .status(ErrorCode.METHOD_NOT_ALLOWED.getHttpStatus())
                .body(ErrorResponse.of(ErrorCode.METHOD_NOT_ALLOWED));
    }

    @ExceptionHandler(AsyncRequestNotUsableException.class)
    public ResponseEntity<Void> handleDisconnected(AsyncRequestNotUsableException e) {
        log.atDebug().log("[요청] 클라이언트 연결 종료");
        return null;
    }

    @ExceptionHandler(TaskRejectedException.class)
    public ResponseEntity<ErrorResponse> handleTaskRejected(
            TaskRejectedException e,
            HttpServletRequest request
    ) {
        log.atWarn()
                .setCause(e)
                .addKeyValue("method", request.getMethod())
                .addKeyValue("uri", request.getRequestURI())
                .log("[요청] 비동기 작업 대기열 초과");
        return ResponseEntity
                .status(ErrorCode.SERVER_BUSY.getHttpStatus())
                .body(ErrorResponse.of(ErrorCode.SERVER_BUSY));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(
            Exception e,
            HttpServletRequest request
    ) {
        log.atError()
                .setCause(e)
                .addKeyValue("method", request.getMethod())
                .addKeyValue("uri", request.getRequestURI())
                .log("[요청] 처리되지 않은 서버 예외");
        return ResponseEntity
                .status(ErrorCode.INTERNAL_ERROR.getHttpStatus())
                .body(ErrorResponse.of(ErrorCode.INTERNAL_ERROR));
    }
}
