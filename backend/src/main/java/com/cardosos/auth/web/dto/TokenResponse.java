package com.cardosos.auth.web.dto;

public record TokenResponse(String accessToken, String refreshToken, long expiresIn) {
}
