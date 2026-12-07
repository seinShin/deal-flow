package com.seinshin.dealFlow.domain.company.dto;


import com.seinshin.dealFlow.domain.company.entity.CompanyType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 등록/수정 요청 본문.
 * 검증에 실패하면 GlobalExceptionHandler가 400 + fieldErrors로 응답
 */
public record CompanyRequest (

        @NotBlank(message="기업명은 필수입니다.")
        @Size(max=100, message="기업명은 100자 이하로 입력해주세요.")
        String name,

        @NotBlank(message="사업자등록번호는 필수입니다.")
        @Pattern(regexp = "^\\d{3}-?\\d{2}-?\\d{5}$", message = "사업자등록번호는 숫자 10자리입니다. (예: 123-45-67890)")
        String bizRegNo,

        @NotNull(message="기업유형은 필수값입니다.")
        CompanyType companyType,

        @Size(max = 10, message = "신용등급은 10자 이하로 입력해 주세요.")
        String creditGrade,

        @Size(max = 50, message = "담당자명은 50자 이하로 입력해 주세요.")
        String contactName,

        @Pattern(regexp = "^$|^\\d{2,3}-?\\d{3,4}-?\\d{4}$", message = "연락처 형식이 올바르지 않습니다. (예: 010-1234-5678)")
        String contactPhone,

        @Size(max = 1000, message = "비고는 1000자 이하로 입력해 주세요.")
        String memo
){

}