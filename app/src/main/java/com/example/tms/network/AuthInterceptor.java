package com.example.tms.network;

public class AuthInterceptor {
    private String token;

    public AuthInterceptor(String token) {
        this.token = token;
    }

    public String getToken() {
        return token;
    }
}
