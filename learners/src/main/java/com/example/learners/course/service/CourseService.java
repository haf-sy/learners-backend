package com.example.learners.course.service;

import com.example.learners.course.model.Course;
import com.example.learners.course.repository.CourseRepository;
import com.example.learners.shared.service.CloudinaryService;
import com.example.learners.track.model.Track;
import com.example.learners.track.repository.TrackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final TrackRepository trackRepository;
    private final CloudinaryService cloudinaryService;

    @Autowired
    public CourseService(CourseRepository courseRepository,
                         TrackRepository trackRepository,
                         CloudinaryService cloudinaryService) {
        this.courseRepository = courseRepository;
        this.trackRepository = trackRepository;
        this.cloudinaryService = cloudinaryService;
    }

    public ResponseEntity<?> createCourse(String title, String description, Long trackId, MultipartFile imageFile) {
        try {
            Optional<Track> optionalTrack = trackRepository.findById(trackId);
            if (optionalTrack.isEmpty()) {
                return ResponseEntity.badRequest().body("Track not found");
            }

            String imageUrl = cloudinaryService.uploadImage(imageFile);

            Course course = new Course();
            course.setTitle(title);
            course.setDescription(description);
            course.setImagePath(imageUrl);
            course.setTrack(optionalTrack.get());
            course.setCreatedAt(LocalDateTime.now());
            course.setUpdatedAt(LocalDateTime.now());

            Course savedCourse = courseRepository.save(course);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Course created successfully",
                    "course", savedCourse
            ));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error uploading image: " + e.getMessage());
        }
    }

    public Course updateCourse(Long courseId, String title, String description, Long trackId, MultipartFile imageFile) throws IOException {
        Optional<Course> courseOptional = courseRepository.findById(courseId);
        if (courseOptional.isEmpty()) {
            throw new RuntimeException("Course not found");
        }

        Course course = courseOptional.get();
        course.setTitle(title);
        course.setDescription(description);
        course.setUpdatedAt(LocalDateTime.now());

        Track track = trackRepository.findById(trackId)
                .orElseThrow(() -> new RuntimeException("Track not found"));
        course.setTrack(track);

        if (imageFile != null && !imageFile.isEmpty()) {
            String imageUrl = cloudinaryService.uploadImage(imageFile);
            course.setImagePath(imageUrl);
        }

        return courseRepository.save(course);
    }

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }


    public Optional<Course> getCourseById(Long id) {
        return courseRepository.findById(id);
    }

    public boolean deleteCourseById(Long id) {
        if (courseRepository.existsById(id)) {
            courseRepository.deleteById(id);
            return true;
        }
        return false;
    }


}








