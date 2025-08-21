package com.example.learners.invoice.dtos;

import java.time.LocalDate;

public class InvoiceRequest {
    private Long learner;
    private Double amount;
    private LocalDate dueDate;
    private String paystackCallbackUrl;
    private String paymentDetails;
    private Boolean isPaid = false;

    public Long getLearner() { return learner; }
    public void setLearner(Long learner) { this.learner = learner; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public String getPaystackCallbackUrl() { return paystackCallbackUrl; }
    public void setPaystackCallbackUrl(String paystackCallbackUrl) { this.paystackCallbackUrl = paystackCallbackUrl; }

    public String getPaymentDetails() { return paymentDetails; }
    public void setPaymentDetails(String paymentDetails) { this.paymentDetails = paymentDetails; }

    public Boolean getIsPaid() { return isPaid; }
    public void setIsPaid(Boolean isPaid) { this.isPaid = isPaid; }

}

