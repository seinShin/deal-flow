package com.seinshin.dealFlow.domain.company.dto;

import com.seinshin.dealFlow.domain.company.entity.Company;
import com.seinshin.dealFlow.domain.company.entity.CompanyType;

import java.time.LocalDateTime;

/**
 * 응답 본문.
 * 필요한 값만 사용
 */
public record CompanyResponse (
        Long id,
        String name,
        String bizRegNo,
        CompanyType companyType,
        String companyTypeLabel,
        String creditGrade,
        String contactName,
        String contactPhone,
        String memo,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
){
    /** DTO 변환 계층 */
    public static CompanyResponse from(Company c) {
        return new CompanyResponse(
                c.getId(),
                c.getName(),
                c.getBizRegNo(),
                c.getCompanyType(),
                c.getCompanyType().getLabel(),
                c.getCreditGrade(),
                c.getContactName(),
                c.getContactPhone(),
                c.getMemo(),
                c.getCreatedAt(),
                c.getUpdatedAt()
        );
    }
}
