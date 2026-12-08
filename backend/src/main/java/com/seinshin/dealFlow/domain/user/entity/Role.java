package com.seinshin.dealFlow.domain.user.entity;


/**
 * 사용자 역할.
 * Spring Security에서는 "ROLE_" 을 앞에 붙인 이름(ROLE_ADMIN 등)으로 권한을 검사한다.
 */
public enum Role {
    ADMIN("관리자"),
    MANAGER("담당자"),
    VIEWER("조회자");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public String authority() {
        return "ROLE_" + name();
    }
}
