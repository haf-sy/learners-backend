package com.example.learners.learner.controller;



import com.example.learners.auth.model.User;

import com.example.learners.learner.service.LearnerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

@RestController
@RequestMapping("/api/learners")
public class LearnerController {

    private final LearnerService learnerService;

    @Autowired
    public LearnerController(LearnerService learnerService) {
        this.learnerService = learnerService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getLearnerById(@PathVariable Long id) {
        Optional<User> learner = learnerService.getLearnerById(id);
        if (learner.isPresent()) {
            return ResponseEntity.ok(learner.get());
        } else {
            return ResponseEntity.status(404).body("Learner not found");
        }

    }
    @GetMapping
    public ResponseEntity<?> getAllLearners() {
        return ResponseEntity.ok(learnerService.getAllLearners());
    }


    @PutMapping("/{id}")
    public ResponseEntity<?> updateLearner(
            @PathVariable Long id,
            @RequestParam String firstName,
            @RequestParam String lastName,
            @RequestParam String email,
            @RequestParam String contact,
            @RequestParam String location,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) MultipartFile profileImage
    ) {
        return learnerService.updateLearner(id, firstName, lastName, email, contact, location, description, profileImage);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteLearner(@PathVariable Long id) {
        return learnerService.deleteLearnerById(id);
    }
}

