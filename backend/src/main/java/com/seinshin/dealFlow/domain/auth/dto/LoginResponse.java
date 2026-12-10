package com.seinshin.dealFlow.domain.auth.dto;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        UserInfo userInfo
) {
}
