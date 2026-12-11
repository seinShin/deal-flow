package com.seinshin.dealFlow.global.security;


import com.seinshin.dealFlow.domain.user.entity.Role;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Spring 없이 JwtProvider만 직접 만들어서 테스트한다 */
public class JwtProviderTest {

    private static final String SECRET = "test-secret-key-for-jwt-must-be-32-bytes-or-more";
    private final LoginUser user = new LoginUser(1L, "manager", "홍길동", Role.MANAGER);


    @Test
    @DisplayName("만든 토큰을 다시 읽으면 같은 사용자 정보가 나온다")
    void createAndParse() {
        JwtProvider provider = new JwtProvider(SECRET, 60);

        LoginUser parsed = provider.parse(provider.createToken(user));

        assertThat(parsed).isEqualTo(user);
    }

    @Test
    @DisplayName("다른 키로 서명된 토큰은 검증에 실패한다 (위조 방지)")
    void wrongKey() {
        String token = new JwtProvider("another-secret-key-another-secret-key-123", 60).createToken(user);

        assertThatThrownBy(() -> new JwtProvider(SECRET, 60).parse(token))
                .isInstanceOf(JwtException.class);
    }

    @Test
    @DisplayName("만료된 토큰은 ExpiredJwtException")
    void expired() {
        JwtProvider provider = new JwtProvider(SECRET, -1); // 1분 전에 이미 만료되는 토큰
        String token = provider.createToken(user);

        assertThatThrownBy(() -> provider.parse(token))
                .isInstanceOf(ExpiredJwtException.class);
    }

    @Test
    @DisplayName("secret이 32바이트보다 짧으면 앱이 시작되지 않는다")
    void shortSecret() {
        assertThatThrownBy(() -> new JwtProvider("too-short", 60))
                .isInstanceOf(IllegalStateException.class);
    }
}
