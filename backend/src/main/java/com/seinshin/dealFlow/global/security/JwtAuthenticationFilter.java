package com.seinshin.dealFlow.global.security;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;


/**
 * 모든 요청마다 한 번 실행되는 필터.
 * Authorization: Bearer <토큰> 헤더가 있으면 토큰을 검증해서 "누가 보냈는지"를 SecurityContext에 넣는다.
 *
 * - 토큰이 없거나 잘못돼도 여기서 요청을 막지 않는다. "로그인 안 한 사람"으로 다음으로 넘길 뿐이다.
 * - 실제로 막을지(401/403)는 SecurityConfig의 URL 규칙이 정한다.
 *   → 로그인 API, health 처럼 토큰 없이 열어 둔 경로는 그대로 통과한다.
 *
 * @Component 를 붙이지 않는다: 붙이면 Spring Boot가 일반 서블릿 필터로도 한 번 더 등록한다.
 * SecurityConfig에서 직접 만들어 Security 필터 체인에만 넣는다.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    /** 만료 여부를 401 응답 메시지에 쓰기 위해 요청에 표시해 둔다 (RestAuthenticationEntryPoint가 읽음) */
    public static final String TOKEN_EXPIRED_ATTR = "jwt.expired";

    private static final String PREFIX = "Bearer ";

    private final JwtProvider jwtProvider;

    public JwtAuthenticationFilter(JwtProvider jwtProvider) {
        this.jwtProvider = jwtProvider;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith(PREFIX)) {
            String token = header.substring(PREFIX.length());
            try {
                LoginUser user = jwtProvider.parse(token);
                var authentication = new UsernamePasswordAuthenticationToken(user, null, user.authorities());
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (ExpiredJwtException e) {
                request.setAttribute(TOKEN_EXPIRED_ATTR, true);
                SecurityContextHolder.clearContext();
            } catch (JwtException | IllegalArgumentException e) {
                SecurityContextHolder.clearContext();
            }
        }

        chain.doFilter(request, response);
    }
}
