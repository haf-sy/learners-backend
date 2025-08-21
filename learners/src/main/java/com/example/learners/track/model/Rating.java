package com.example.learners.track.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class Rating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int rating; // 1–5
    private String review;

    @ManyToOne
    @JoinColumn(name = "track_id")
    private Track track;

    private LocalDateTime createdAt = LocalDateTime.now();

    // === GETTERS ===

    public Long getId() {
        return id;
    }

    public int getRating() {
        return rating;
    }

    public String getReview() {
        return review;
    }

    public Track getTrack() {
        return track;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // === SETTERS ===

    public void setId(Long id) {
        this.id = id;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public void setReview(String review) {
        this.review = review;
    }

    public void setTrack(Track track) {
        this.track = track;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
