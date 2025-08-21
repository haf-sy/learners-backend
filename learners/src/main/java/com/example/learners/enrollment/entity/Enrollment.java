package com.example.learners.enrollment.entity;





import com.example.learners.auth.model.User;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "enrollments")
public class Enrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID) // or GenerationType.IDENTITY if using numeric ids
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "learner_id", nullable = false)
    private User learner;

    @Column(nullable = false)
    private String track;

    @Column(nullable = false)
    private Double amount;

    @Column(nullable = false)
    private String status; // e.g., pending, paid, canceled

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "paystack_reference")
    private String paystackReference;

    @Column(name = "paystack_payment_url")
    private String paystackPaymentUrl;

    // ====== Getters and Setters ======

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public User getLearner() {
        return learner;
    }

    public void setLearner(User learner) {
        this.learner = learner;
    }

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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public String getPaystackReference() {
        return paystackReference;
    }

    public void setPaystackReference(String paystackReference) {
        this.paystackReference = paystackReference;
    }

    public String getPaystackPaymentUrl() {
        return paystackPaymentUrl;
    }

    public void setPaystackPaymentUrl(String paystackPaymentUrl) {
        this.paystackPaymentUrl = paystackPaymentUrl;
    }
}


