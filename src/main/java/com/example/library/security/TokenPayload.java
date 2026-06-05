package com.example.library.security;

public class TokenPayload {
    private final Long userId;
    private final String role;

    public TokenPayload(Long userId, String role) {
        this.userId = userId;
        this.role = role;
    }

    public Long getUserId() {
        return userId;
    }

    public String getRole() {
        return role;
    }
}
