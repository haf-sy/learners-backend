package com.example.learners.learner.service;



import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.example.learners.auth.model.Role;
import com.example.learners.auth.model.User;
import com.example.learners.auth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class LearnerService {

    private final UserRepository userRepository;
    private final Cloudinary cloudinary;

    @Autowired
    public LearnerService(UserRepository userRepository, Cloudinary cloudinary) {
        this.userRepository = userRepository;
        this.cloudinary = cloudinary;
    }

    public Optional<User> getLearnerById(Long id) {
        return userRepository.findById(id)
                .filter(user ->Role.LEARNER.equals(user.getRole()));
    }

    public List<User> getAllLearners() {
        return userRepository.findAll().stream()
                .filter(user -> Role.LEARNER.equals(user.getRole()))
                .collect(Collectors.toList());
    }




    public ResponseEntity<?> updateLearner(Long id,
                                           String firstName,
                                           String lastName,
                                           String email,
                                           String contact,
                                           String location,
                                           String description,
                                           MultipartFile profileImage) {
        //  Find learner
        Optional<User> userOptional = getLearnerById(id);
        if (userOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", "Learner not found"));
        }

        User learner = userOptional.get();

        //  Update basic fields
        learner.setFirstName(firstName);
        learner.setLastName(lastName);
        learner.setEmail(email);
        learner.setContact(contact);
        learner.setLocation(location);
        learner.setDescription(description);

        // Upload image to Cloudinary
        if (profileImage != null && !profileImage.isEmpty()) {
            try {
                Map<?, ?> uploadResult = cloudinary.uploader().upload(
                        profileImage.getBytes(),
                        ObjectUtils.asMap(
                                "folder", "learners", // optional: store in a folder
                                "resource_type", "image"
                        )
                );
                String imageUrl = uploadResult.get("secure_url").toString();
                learner.setProfileImageUrl(imageUrl);
            } catch (IOException e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(Map.of("success", false, "message", "Failed to upload image: " + e.getMessage()));
            }
        }

        //  Save learner
        userRepository.save(learner);

        //  Return response
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Learner profile updated successfully",
                "learner", learner
        ));
    }


    public ResponseEntity<?> deleteLearnerById(Long id) {
        Optional<User> learner = userRepository.findById(id)
                .filter(user ->  Role.LEARNER.equals(user.getRole()));

        if (learner.isPresent()) {
            userRepository.deleteById(id);
            return ResponseEntity.ok("Learner deleted successfully");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Learner not found or not a learner");
        }
}
}

