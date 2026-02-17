package com.tourism.payload;

public class JwtResponse {

    private String token;
    private String email;

    public JwtResponse(String token, String email) {
        this.token = token;
        this.email = email;
    }

    // Getters
    public String getToken() { return token; }
    public String getEmail() { return email; }
}
