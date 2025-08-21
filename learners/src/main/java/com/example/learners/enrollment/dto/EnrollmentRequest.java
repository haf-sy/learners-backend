package com.example.learners.enrollment.dto;



public class EnrollmentRequest {
    private String track;
    private Double amount; // optional
    private String paystackCallbackUrl;

    // Getters and Setters
    public String getTrack() {
        return track;
    }

    public void setTrack(String track) {
        this.track = track;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getPaystackCallbackUrl() {
        return paystackCallbackUrl;
    }

    public void setPaystackCallbackUrl(String paystackCallbackUrl) {
        this.paystackCallbackUrl = paystackCallbackUrl;
    }
}

