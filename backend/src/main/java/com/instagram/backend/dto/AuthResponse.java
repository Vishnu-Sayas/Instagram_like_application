package com.instagram.backend.dto;

public class AuthResponse {
    private String token;
    private UserResponse user;

    public AuthResponse() {}
    public AuthResponse(String token, UserResponse user) {
        this.token = token;
        this.user = user;
    }
    
    // For backwards compatibility with old AuthService
    public AuthResponse(String token, String id, String username, String email, String fullName, String role, boolean isPrivate) {
        this.token = token;
        this.user = new UserResponse();
        this.user.setId(id);
        this.user.setUsername(username);
        this.user.setEmail(email);
        this.user.setFullName(fullName);
        this.user.setPrivate(isPrivate);
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public UserResponse getUser() { return user; }
    public void setUser(UserResponse user) { this.user = user; }
}
