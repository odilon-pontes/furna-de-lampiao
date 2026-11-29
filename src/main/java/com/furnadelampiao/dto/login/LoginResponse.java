package com.furnadelampiao.dto.login;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn
) {
}
