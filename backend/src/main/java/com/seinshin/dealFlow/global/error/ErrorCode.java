package com.seinshin.dealFlow.global.error;


import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * 서비스 전체에서 쓰는 에러 목록.
 * 새 에러가 필요하면 여기에 한 줄 추가하고, 서비스 코드에서
 *   throw new BusinessException(ErrorCode.XXX);
 * 로 던지면 GlobalExceptionHandler가 알아서 응답으로 바꿔 준다.
 */

@Getter
public enum ErrorCode {
    // ===== 공통 =====
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "입력값이 올바르지 않습니다."),
    INVALID_TYPE(HttpStatus.BAD_REQUEST, "요청 값의 형식이 올바르지 않습니다."),
    NOT_FOUND(HttpStatus.NOT_FOUND, "요청한 데이터를 찾을 수 없습니다."),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "지원하지 않는 요청 방식입니다."),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 내부 오류가 발생했습니다."),

    // ===== 인증/권한 (2단계) =====
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다."),
    TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "로그인이 만료되었습니다. 다시 로그인해 주세요."),
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "아이디 또는 비밀번호가 올바르지 않습니다."),
    FORBIDDEN(HttpStatus.FORBIDDEN, "이 작업을 할 권한이 없습니다."),

    // ===== 거래상대방 (1단계에서 사용) =====
    COMPANY_NOT_FOUND(HttpStatus.NOT_FOUND, "거래상대방을 찾을 수 없습니다."),
    DUPLICATE_BIZ_REG_NO(HttpStatus.CONFLICT, "이미 등록된 사업자등록번호입니다.");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }
}
