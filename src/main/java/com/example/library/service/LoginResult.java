package com.example.library.service;

public class LoginResult {
    private final String token;
    private final String displayName;
    private final String role;

    public LoginResult(String token, String displayName, String role) {
        this.token = token;
        this.displayName = displayName;
        this.role = role;
    }

    public String getToken() { return token; }
    public String getDisplayName() { return displayName; }
    public String getRole() { return role; }
}
