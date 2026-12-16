package com.seinshin.dealFlow.domain.auth.dto;

import com.seinshin.dealFlow.domain.user.entity.Role;
import com.seinshin.dealFlow.domain.user.entity.User;

/** 화면에 보여줄 사용자 정보 */
public record UserInfo(
        Long id,
        String loginId,
        String name,
        String department,
        Role role,
        String roleLabel
) {
    public static UserInfo from(User user){
        return new UserInfo(
                user.getId(),
                user.getLoginId(),
                user.getName(),
                user.getDepartment(),
                user.getRole(),
                user.getRole().getLabel()
        );
    }
}
