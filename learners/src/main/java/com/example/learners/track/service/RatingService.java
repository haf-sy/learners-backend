package com.example.learners.track.service;

import com.example.learners.track.model.Rating;
import com.example.learners.track.model.Track;
import com.example.learners.track.repository.RatingRepository;
import com.example.learners.track.repository.TrackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RatingService {

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private TrackRepository trackRepository;

    public List<Rating> getRatingsForTrack(Long trackId) {
        return ratingRepository.findByTrackId(trackId);
    }

    public Rating addRatingToTrack(Long trackId, Rating rating) {
        Track track = trackRepository.findById(trackId)
                .orElseThrow(() -> new RuntimeException("Track not found"));

        rating.setTrack(track);
        return ratingRepository.save(rating);
    }
}

