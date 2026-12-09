package com.codex.biblioteca_api.dto.auth;

public record TokenResponse(String token, String refreshToken) {
}
