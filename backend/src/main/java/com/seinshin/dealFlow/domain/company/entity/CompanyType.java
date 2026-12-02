package com.seinshin.dealFlow.domain.company.entity;

import lombok.Getter;

/**
 * 기업 유형. DB에는 이름(LARGE 등) 그대로 문자열로 저장된다.
 */
@Getter
public enum CompanyType {
    LARGE("대기업"),
    MID("중견기업"),
    SMALL("중소기업");

    private final String label;

    CompanyType(String label) {
        this.label = label;
    }
}
