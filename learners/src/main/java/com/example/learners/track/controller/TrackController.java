package com.example.learners.track.controller;



import com.example.learners.track.model.Track;
import com.example.learners.track.service.TrackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/tracks")
public class TrackController {

    private final TrackService trackService;

    @Autowired
    public TrackController(TrackService trackService) {
        this.trackService = trackService;
    }

    @PostMapping
    public ResponseEntity<?> createTrack(
            @RequestParam String name,
            @RequestParam Double price,
            @RequestParam String instructor,
            @RequestParam String duration,
            @RequestParam String description,
            @RequestParam(required = false) MultipartFile image
    ) {
        try {
            Track saved = trackService.createTrack(name, price, instructor, duration, description, image);
            return ResponseEntity.ok(saved);
        } catch (IOException e) {
            return ResponseEntity.status(500).body("Image upload failed: " + e.getMessage());
        }
    }



    //  GET ALL TRACKS
    @GetMapping
    public ResponseEntity<List<Track>> getAllTracks() {
        return ResponseEntity.ok(trackService.getAllTracks());
    }

    // GET SINGLE TRACK
    @GetMapping("/{id}")
    public ResponseEntity<?> getTrackById(@PathVariable Long id) {
        Optional<Track> track = trackService.getTrackById(id);
        if (track.isPresent()) {
            return ResponseEntity.ok(track.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Track not found");
        }
    }



    //  UPDATE TRACK
    @PutMapping("/{id}")
    public ResponseEntity<?> updateTrack(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam Double price,
            @RequestParam String instructor,
            @RequestParam String duration,
            @RequestParam String description,
            @RequestParam(required = false) MultipartFile image
    ) throws IOException {
        return ResponseEntity.ok(trackService.updateTrack(id, name, price, instructor, duration, description, image));
    }

    //  DELETE TRACK
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTrack(@PathVariable Long id) {
        boolean deleted = trackService.deleteTrack(id);
        if (deleted) {
            return ResponseEntity.ok("Track deleted successfully");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Track not found");
        }
    }

    //GET RATINGS FOR A TRACK
    @GetMapping("/{id}/ratings")
    public ResponseEntity<?> getTrackRatings(@PathVariable Long id) {
        return ResponseEntity.ok(trackService.getRatingsForTrack(id));
    }

}

