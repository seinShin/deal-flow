package com.seinshin.dealFlow.global.error;

import org.springframework.validation.FieldError;

import java.util.List;

/**
 * 모든 API의 에러 응답 형식.
 *
 * {
 *   "code": "INVALID_INPUT",
 *   "message": "입력값이 올바르지 않습니다.",
 *   "fieldErrors": [ { "field": "name", "message": "기업명은 필수입니다." } ]
 * }
 *
 * fieldErrors는 입력값 검증 실패일 때만 채워지고, 나머지는 빈 배열.
 * 프론트는 field 이름으로 해당 입력칸 아래에 메시지를 띄우면 된다.
 */
public record ErrorResponse(String code, String message, List<FieldError> fieldErrors) {
    public record FieldError(String field, String message){
    }

    public static ErrorResponse of(ErrorCode errorCode){
        return new ErrorResponse(errorCode.name(), errorCode.getMessage(), List.of());
    }

    public static ErrorResponse of(ErrorCode errorCode, String message){
        return new ErrorResponse(errorCode.name(), message, List.of());
    }

    public static ErrorResponse of(ErrorCode errorCode, List<FieldError> fieldErrors){
        return new ErrorResponse(errorCode.name(), errorCode.getMessage(), fieldErrors);
    }


}