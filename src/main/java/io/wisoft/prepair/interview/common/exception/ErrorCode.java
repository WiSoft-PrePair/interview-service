package io.wisoft.prepair.interview.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // 공통 | 요청 형식·권한·경로 오류
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "잘못된 입력입니다."),
    INVALID_PATH_VARIABLE(HttpStatus.BAD_REQUEST, "잘못된 경로 변수입니다."),
    INVALID_JSON_FORMAT(HttpStatus.BAD_REQUEST, "올바르지 않은 JSON 형식입니다."),
    MISSING_REQUEST_HEADER(HttpStatus.BAD_REQUEST, "필수 요청 헤더가 없습니다."),
    FORBIDDEN(HttpStatus.FORBIDDEN, "접근 권한이 없습니다."),
    RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, "요청한 경로를 찾을 수 없습니다."),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "지원하지 않는 HTTP 메서드입니다."),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 오류가 발생했습니다."),
    SERVER_BUSY(HttpStatus.SERVICE_UNAVAILABLE, "요청이 몰려 처리하지 못했습니다. 잠시 후 다시 시도해 주세요."),

    // 텍스트 면접 | 질문 받기·질문 풀 생성
    QUESTION_NOT_FOUND(HttpStatus.NOT_FOUND, "질문을 찾을 수 없습니다."),
    JOB_NOT_SET(HttpStatus.BAD_REQUEST, "직무를 먼저 설정해 주세요."),
    DAILY_LIMIT_EXCEEDED(HttpStatus.CONFLICT, "오늘 받을 수 있는 질문을 모두 받았습니다."),
    QUESTION_POOL_EXHAUSTED(HttpStatus.CONFLICT, "이 카테고리에 남은 질문이 없습니다."),
    QUESTION_ASSIGN_CONFLICT(HttpStatus.CONFLICT, "요청이 겹쳤습니다. 잠시 후 다시 시도해 주세요."),
    QUESTION_POOL_GENERATING(HttpStatus.CONFLICT, "이미 질문 풀을 생성하고 있습니다. 끝난 뒤 다시 시도해 주세요."),
    POOL_QUESTION_DUPLICATED(HttpStatus.CONFLICT, "같은 질문이 이미 있습니다."),

    // 화상 면접 세션 | 시작·종료와 하루 한도
    VIDEO_SESSION_NOT_FOUND(HttpStatus.NOT_FOUND, "면접 세션을 찾을 수 없습니다."),
    VIDEO_SESSION_CLOSED(HttpStatus.CONFLICT, "이미 종료된 면접입니다."),
    VIDEO_REPORT_NOT_READY(HttpStatus.CONFLICT, "리포트가 아직 준비되지 않았습니다."),
    VIDEO_DAILY_LIMIT_EXCEEDED(HttpStatus.CONFLICT, "오늘 볼 수 있는 화상 면접을 모두 사용했습니다."),
    VIDEO_ASSIGN_CONFLICT(HttpStatus.CONFLICT, "요청이 겹쳤습니다. 잠시 후 다시 시도해 주세요."),
    VIDEO_SET_NOT_FOUND(HttpStatus.NOT_FOUND, "질문 세트를 찾을 수 없습니다."),
    VIDEO_QUESTION_NOT_FOUND(HttpStatus.NOT_FOUND, "질문을 찾을 수 없습니다."),

    // 화상 면접 업로드 | 음성·영상 형식과 업로드 여부
    AUDIO_TYPE_NOT_ALLOWED(HttpStatus.BAD_REQUEST, "webm 또는 mp4 음성만 올릴 수 있습니다."),
    VIDEO_TYPE_NOT_ALLOWED(HttpStatus.BAD_REQUEST, "webm 또는 mp4 영상만 올릴 수 있습니다."),
    AUDIO_NOT_UPLOADED(HttpStatus.BAD_REQUEST, "음성이 아직 업로드되지 않았습니다."),
    VIDEO_NOT_UPLOADED(HttpStatus.BAD_REQUEST, "영상이 아직 업로드되지 않았습니다."),

    // 화상 면접 답변 | 제출 중복·조회
    VIDEO_ANSWER_DUPLICATED(HttpStatus.CONFLICT, "이미 제출한 답변입니다."),
    VIDEO_ANSWER_NOT_FOUND(HttpStatus.NOT_FOUND, "답변을 찾을 수 없습니다."),

    // 외부 연동 회원 서비스 | 호출 실패·연결 불가
    MEMBER_SERVICE_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "회원 서비스 요청 처리 중 오류가 발생했습니다."),
    MEMBER_SERVICE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "회원 서비스에 연결할 수 없습니다."),

    // 외부 연동 OpenAI | 응답 실패·형식 오류
    OPENAI_API_ERROR(HttpStatus.SERVICE_UNAVAILABLE, "AI 응답을 받지 못했습니다. 잠시 후 다시 시도해 주세요."),
    OPENAI_INVALID_RESPONSE(HttpStatus.SERVICE_UNAVAILABLE, "AI 응답을 받지 못했습니다. 잠시 후 다시 시도해 주세요."),

    // 외부 연동 Gemini | 응답 실패·형식 오류·파일 처리 실패
    GEMINI_API_ERROR(HttpStatus.SERVICE_UNAVAILABLE, "AI 응답을 받지 못했습니다. 잠시 후 다시 시도해 주세요."),
    GEMINI_INVALID_RESPONSE(HttpStatus.SERVICE_UNAVAILABLE, "AI 응답을 받지 못했습니다. 잠시 후 다시 시도해 주세요."),
    GEMINI_FILE_FAILED(HttpStatus.SERVICE_UNAVAILABLE, "영상을 처리하지 못했습니다.");

    private final HttpStatus httpStatus;
    private final String message;
}
