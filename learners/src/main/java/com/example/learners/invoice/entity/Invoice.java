package com.example.learners.invoice.entity;

import com.example.learners.auth.model.User;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "invoices")
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "learner_id", nullable = false)
    private User learner;

    private Double amount;
    private LocalDate dueDate;
    private String paystackCallbackUrl;
    private String paymentDetails;
    private Boolean isPaid = false;
    private LocalDateTime createdAt = LocalDateTime.now();
    private String paystackReference;
    private String paystackPaymentUrl;

    public Invoice() {}


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getLearner() { return learner; }
    public void setLearner(User learner) { this.learner = learner; }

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


    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getPaystackReference() { return paystackReference; }
    public void setPaystackReference(String paystackReference) { this.paystackReference = paystackReference; }

    public String getPaystackPaymentUrl() { return paystackPaymentUrl; }
    public void setPaystackPaymentUrl(String paystackPaymentUrl) { this.paystackPaymentUrl = paystackPaymentUrl; }

}

