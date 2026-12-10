package com.seinshin.dealFlow.domain.auth.service;


import com.seinshin.dealFlow.domain.user.repository.UserRepository;
import com.seinshin.dealFlow.global.security.JwtProvider;
import io.jsonwebtoken.Jwt;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    UserRepository userRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final JwtProvider jwtProvider = new JwtProvider("test-secret-key-for-jwt-must-be-32-bytes-or-more", 60);

    private AuthService authService;
}
