package com.example.learners.track.repository;

import com.example.learners.track.model.Rating;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RatingRepository extends JpaRepository<Rating, Long> {
    List<Rating> findByTrackId(Long trackId);
}

