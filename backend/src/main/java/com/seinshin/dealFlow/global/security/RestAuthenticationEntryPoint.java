package com.seinshin.dealFlow.global.security;


import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import com.seinshin.dealFlow.global.error.ErrorCode;
import java.io.IOException;

/**
 * 401: 로그인이 필요한 API에 로그인 안 한(토큰 없음/잘못됨/만료) 상태로 들어왔을 때.
 * 기본 동작(로그인 페이지로 리다이렉트) 대신 JSON 에러를 돌려준다.
 * 토큰없음/잘못됨/만료 > 인증실패 상황
 */
@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        boolean expired = Boolean.TRUE.equals(request.getAttribute(JwtAuthenticationFilter.TOKEN_EXPIRED_ATTR));
        SecurityErrorWriter.write(response, expired ? ErrorCode.TOKEN_EXPIRED : ErrorCode.UNAUTHORIZED);
    }
}
