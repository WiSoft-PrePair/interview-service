package io.wisoft.prepair.interview.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // 공통
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "잘못된 입력입니다."),
    INVALID_PATH_VARIABLE(HttpStatus.BAD_REQUEST, "잘못된 경로 변수입니다."),
    INVALID_JSON_FORMAT(HttpStatus.BAD_REQUEST, "올바르지 않은 JSON 형식입니다."),
    MISSING_REQUEST_HEADER(HttpStatus.BAD_REQUEST, "필수 요청 헤더가 없습니다."),
    FORBIDDEN(HttpStatus.FORBIDDEN, "접근 권한이 없습니다."),
    RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, "요청한 경로를 찾을 수 없습니다."),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "지원하지 않는 HTTP 메서드입니다."),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 오류가 발생했습니다."),

    // 면접
    JOB_MATCH_NOT_FOUND(HttpStatus.NOT_FOUND, "회원의 직무 매핑을 찾을 수 없습니다."),
    QUESTION_NOT_FOUND(HttpStatus.NOT_FOUND, "질문을 찾을 수 없습니다."),
    JOB_NOT_SET(HttpStatus.BAD_REQUEST, "직무를 먼저 설정해 주세요."),
    DAILY_LIMIT_EXCEEDED(HttpStatus.CONFLICT, "오늘 받을 수 있는 질문을 모두 받았습니다."),
    QUESTION_POOL_EXHAUSTED(HttpStatus.CONFLICT, "이 카테고리에 남은 질문이 없습니다."),
    QUESTION_ASSIGN_CONFLICT(HttpStatus.CONFLICT, "요청이 겹쳤습니다. 잠시 후 다시 시도해 주세요."),
    QUESTION_POOL_GENERATING(HttpStatus.CONFLICT, "이미 질문 풀을 생성하고 있습니다. 끝난 뒤 다시 시도해 주세요."),
    ANSWER_NOT_FOUND(HttpStatus.NOT_FOUND, "답변을 찾을 수 없습니다."),
    SESSION_NOT_FOUND(HttpStatus.NOT_FOUND, "면접 세션을 찾을 수 없습니다."),
    SESSION_NOT_FINISHED(HttpStatus.BAD_REQUEST, "아직 종료되지 않은 면접 세션입니다."),
    VIDEO_DAILY_LIMIT_EXCEEDED(HttpStatus.CONFLICT, "오늘 볼 수 있는 화상 면접을 모두 사용했습니다."),
    VIDEO_SET_NOT_FOUND(HttpStatus.NOT_FOUND, "질문 세트를 찾을 수 없습니다."),
    VIDEO_ASSIGN_CONFLICT(HttpStatus.CONFLICT, "요청이 겹쳤습니다. 잠시 후 다시 시도해 주세요."),

    // 영상 처리
    VIDEO_FILE_TOO_LARGE(HttpStatus.CONTENT_TOO_LARGE, "파일 크기가 제한을 초과했습니다. (최대 150MB)"),
    VIDEO_CONVERSION_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "영상 변환에 실패했습니다."),
    FRAME_EXTRACTION_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "영상 프레임 추출에 실패했습니다."),
    STT_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "음성을 텍스트로 변환하지 못했습니다."),

    // 외부 연동 (Member Service | OpenAI)
    MEMBER_SERVICE_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "회원 서비스 요청 처리 중 오류가 발생했습니다."),
    MEMBER_SERVICE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "회원 서비스에 연결할 수 없습니다."),

    OPENAI_API_ERROR(HttpStatus.SERVICE_UNAVAILABLE, "AI 응답을 받지 못했습니다. 잠시 후 다시 시도해 주세요."),
    OPENAI_RESPONSE_PARSE_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "OpenAI 응답을 읽을 수 없습니다."),
    OPENAI_INVALID_RESPONSE(HttpStatus.SERVICE_UNAVAILABLE, "AI 응답을 받지 못했습니다. 잠시 후 다시 시도해 주세요.");

    private final HttpStatus httpStatus;
    private final String message;
}
