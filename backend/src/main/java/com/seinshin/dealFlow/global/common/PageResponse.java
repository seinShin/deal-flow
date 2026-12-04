package com.seinshin.dealFlow.global.common;

import org.springframework.data.domain.Page;
import java.util.List;

/**
 * 목록 응답 공통 형식.
 * Spring의 Page 객체를 그대로 내보내면 형식이 버전마다 달라지고 경고가 나서, 필요한 값만 담는다.
 * { "content": [...], "page": 0, "size": 20, "totalElements": 42, "totalPages": 3 }
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
    public static <T> PageResponse<T> from(Page<T> page){
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}
