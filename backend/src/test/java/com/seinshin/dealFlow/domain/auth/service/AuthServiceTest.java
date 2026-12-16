package com.seinshin.dealFlow.domain.auth.service;


import com.seinshin.dealFlow.domain.auth.dto.LoginRequest;
import com.seinshin.dealFlow.domain.auth.dto.LoginResponse;
import com.seinshin.dealFlow.domain.user.entity.Role;
import com.seinshin.dealFlow.domain.user.entity.User;
import com.seinshin.dealFlow.domain.user.repository.UserRepository;
import com.seinshin.dealFlow.global.error.BusinessException;
import com.seinshin.dealFlow.global.error.ErrorCode;
import com.seinshin.dealFlow.global.security.JwtProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    UserRepository userRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final JwtProvider jwtProvider = new JwtProvider("test-secret-key-for-jwt-must-be-32-bytes-or-more", 60);

    private AuthService authService;


    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, passwordEncoder, jwtProvider);
    }

    private User manager() {
        return User.create("manager", passwordEncoder.encode("manager1234!"), "홍길동", "기업금융1팀", Role.MANAGER);
    }

    @Test
    @DisplayName("아이디·비밀번호가 맞으면 토큰과 사용자 정보를 준다")
    void login_success() {
        when(userRepository.findByLoginId("manager")).thenReturn(Optional.of(manager()));

        LoginResponse res = authService.login(new LoginRequest("manager", "manager1234!"));

        assertThat(res.accessToken()).isNotBlank();
        assertThat(res.tokenType()).isEqualTo("Bearer");
        assertThat(res.user().role()).isEqualTo(Role.MANAGER);
    }

    @Test
    @DisplayName("비밀번호가 틀리면 INVALID_CREDENTIALS")
    void login_wrongPassword() {
        when(userRepository.findByLoginId("manager")).thenReturn(Optional.of(manager()));

        assertThatThrownBy(() -> authService.login(new LoginRequest("manager", "wrong")))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(ErrorCode.INVALID_CREDENTIALS);
    }

    @Test
    @DisplayName("없는 아이디도 같은 에러 (아이디 존재 여부를 알려 주지 않는다)")
    void login_unknownUser() {
        when(userRepository.findByLoginId("nobody")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("nobody", "any")))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(ErrorCode.INVALID_CREDENTIALS);
    }
}
