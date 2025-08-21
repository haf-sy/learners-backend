package com.example.learners.auth.dto;

public class ForgotPasswordRequest {
    private String email;
    private String baseResetURL;

    // Constructors
    public ForgotPasswordRequest() {}

    public ForgotPasswordRequest(String email, String baseResetURL) {
        this.email = email;
        this.baseResetURL = baseResetURL;
    }

    // Getters and Setters
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBaseResetURL() {
        return baseResetURL;
    }

    public void setBaseResetURL(String baseResetURL) {
        this.baseResetURL = baseResetURL;
    }
}

