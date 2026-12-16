package com.seinshin.dealFlow.global.security;

import com.seinshin.dealFlow.domain.user.entity.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;


/**
 * JWT 토큰을 만들고(로그인 성공 시), 검증해서 안의 값을 꺼낸다(요청마다).
 *
 * 토큰 구조: header.payload.signature
 *  - payload에 사용자 id, loginId, name, role 을 담는다 (비밀번호 같은 민감 정보는 절대 넣지 않는다)
 *  - signature는 서버만 아는 secret 키로 만든다 → 누가 payload를 고치면 검증에서 실패한다
 */
@Component
public class JwtProvider {
    private final SecretKey key;
    private  final long expirationMillis;

    public JwtProvider(@Value("${jwt.secret}") String secret,
                       @Value("${jwt.expiration-minutes:60}") long expirationMillis) {

        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("jwt.secret 은 32바이트(영문 32자) 이상이어야 합니다.");
        }

        this.key = Keys.hmacShaKeyFor(bytes);
        this.expirationMillis = expirationMillis * 60_000L;
    }

    /**
     * JWT 토큰 생성
     * @return jwt 토큰
     */
    public String createToken(LoginUser user) {
        Date now = new Date();
        return Jwts.builder()
                .subject(String.valueOf(user.id()))
                .claim("loginId", user.loginId())
                .claim("name", user.name())
                .claim("role", user.role().name())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expirationMillis))
                .signWith(key)
                .compact();
    }

    /**
     * 토큰을 검증하고 사용자 정보를 꺼낸다.
     * 서명이 틀리거나 만료됐으면 io.jsonwebtoken.JwtException(만료는 ExpiredJwtException)이 난다.
     */
    public LoginUser parse(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return new LoginUser(
                Long.valueOf(claims.getSubject()),
                claims.get("loginId", String.class),
                claims.get("name", String.class),
                Role.valueOf(claims.get("role", String.class))
        );
    }

    public long getExpirationSeconds() {
        return expirationMillis / 1000;
    }
}
