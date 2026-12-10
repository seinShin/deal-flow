package com.seinshin.dealFlow.domain.auth.controller;


import com.seinshin.dealFlow.domain.auth.dto.LoginRequest;
import com.seinshin.dealFlow.domain.auth.dto.LoginResponse;
import com.seinshin.dealFlow.domain.auth.dto.UserInfo;
import com.seinshin.dealFlow.domain.auth.service.AuthService;
import com.seinshin.dealFlow.global.security.LoginUser;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** 로그인 */
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest req){
        return authService.login(req);
    }

    /** 내 정보. @AuthenticationPrincipal 로 JwtAuthenticationFilter가 넣어 둔 LoginUser를 받는다 */
    @GetMapping("/me")
    public UserInfo me(@AuthenticationPrincipal LoginUser loginUser){
        return authService.me(loginUser.id());
    }
}
