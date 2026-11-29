package com.furnadelampiao.dto;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn
) {
}
