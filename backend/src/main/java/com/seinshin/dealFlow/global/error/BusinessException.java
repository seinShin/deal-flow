package com.seinshin.dealFlow.global.error;

import lombok.Getter;

/**
 * 비즈니스 규칙 위반을 나타내는 예외.
 *
 * 예) 사업자등록번호 중복
 *   if (companyRepository.existsByBizRegNo(no)) {
 *       throw new BusinessException(ErrorCode.DUPLICATE_BIZ_REG_NO);
 *   }
 */
@Getter
public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    /** 기본 메시지 대신 상황에 맞는 메시지를 쓰고 싶을 때 */
    public BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

}