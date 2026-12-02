package com.seinshin.dealFlow.domain.company.dto;


import com.seinshin.dealFlow.domain.company.entity.CompanyType;

/**
 * 목록 검색 조건. 쿼리 파라미터로 받는다.
 */
public record CompanySearchCondition(
        String name,
        String bizRegNo,
        CompanyType companyType
){
}
