package com.seinshin.dealFlow.global.security;

import com.seinshin.dealFlow.domain.user.entity.Role;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;


/**
 * "지금 요청한 사람" 정보. JWT 토큰 안에 들어 있는 값과 같다.
 *
 * 컨트롤러에서 이렇게 꺼내 쓴다:
 *   public X create(@AuthenticationPrincipal LoginUser loginUser) { loginUser.id() ... }
 * 딜 기능에서 담당자(manager_id), 변경자(changed_by)를 채울 때 이걸 쓴다.
 */
public record LoginUser(Long id, String loginId, String name, Role role) {
    public List<GrantedAuthority> authorities() {
        return List.of(new SimpleGrantedAuthority(role.authority()));
    }
}
