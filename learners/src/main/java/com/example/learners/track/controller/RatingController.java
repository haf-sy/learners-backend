package com.example.learners.track.controller;

import com.example.learners.track.model.Rating;
import com.example.learners.track.service.RatingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tracks/{trackId}/ratings")
public class RatingController {

    @Autowired
    private RatingService ratingService;

    @GetMapping
    public ResponseEntity<List<Rating>> getRatings(@PathVariable Long trackId) {
        List<Rating> ratings = ratingService.getRatingsForTrack(trackId);
        return ResponseEntity.ok(ratings);
    }

    @PostMapping
    public ResponseEntity<Rating> addRating(@PathVariable Long trackId, @RequestBody Rating rating) {
        Rating savedRating = ratingService.addRatingToTrack(trackId, rating);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedRating);
    }
}

