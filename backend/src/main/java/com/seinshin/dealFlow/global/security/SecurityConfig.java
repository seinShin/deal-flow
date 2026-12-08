package com.seinshin.dealFlow.global.security;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * 보안 규칙의 중심. "어떤 URL을 누가 쓸 수 있는가"를 여기서 정한다.
 * 규칙은 위에서부터 순서대로 검사하고, 처음 맞는 규칙이 적용된다 → 구체적인 규칙을 위에 둔다.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtProvider jwtProvider;
    private final RestAuthenticationEntryPoint authenticationEntryPoint;
    private final RestAccessDeniedHandler accessDeniedHandler;

    public SecurityConfig(JwtProvider jwtProvider, RestAuthenticationEntryPoint authenticationEntryPoint, RestAccessDeniedHandler accessDeniedHandler) {
        this.jwtProvider = jwtProvider;
        this.authenticationEntryPoint = authenticationEntryPoint;
        this.accessDeniedHandler = accessDeniedHandler;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
        http
                // JWT 방식(쿠키/세션 안 씀)이라 CSRF, 기본 로그인 폼, HTTP Basic, 세션을 모두 끈다
                .csrf(csrf -> csrf.disable())
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 401/403을 기존 에러 형식(JSON)으로
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))

                .authorizeHttpRequests(auth -> auth
                        // 1) 로그인 없이 열어 둘 경로
                        //    health는 쿠버네티스 프로브가 토큰 없이 부르므로 반드시 열어야 한다 (안 열면 0/1 Running)
                        .requestMatchers("/api/auth/login", "/api/health", "/actuator/health/**", "/error").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()

                        // 2) 거래상대방: 삭제는 관리자만, 등록/수정은 관리자·담당자
                        .requestMatchers(HttpMethod.DELETE, "/api/companies/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/companies/**").hasAnyRole("ADMIN", "MANAGER")
                        .requestMatchers(HttpMethod.PUT, "/api/companies/**").hasAnyRole("ADMIN", "MANAGER")

                        // 3) 나머지 API(조회 포함)는 로그인만 하면 누구나
                        .anyRequest().authenticated())

                // 토큰 검사 필터를 Spring 기본 로그인 필터 앞에 끼워 넣는다
                .addFilterBefore(new JwtAuthenticationFilter(jwtProvider), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /** 비밀번호 암호화. 같은 비밀번호도 매번 다른 값으로 저장되고, 원문으로 되돌릴 수 없다 */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
