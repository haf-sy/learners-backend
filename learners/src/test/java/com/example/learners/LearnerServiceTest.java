package com.example.learners;





import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;
import com.example.learners.auth.model.Role;
import com.example.learners.auth.model.User;
import com.example.learners.auth.repository.UserRepository;
import com.example.learners.learner.service.LearnerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LearnerServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private Cloudinary cloudinary;

    @Mock
    private Uploader uploader;

    @InjectMocks
    private LearnerService learnerService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // Mock Cloudinary uploader() call
        when(cloudinary.uploader()).thenReturn(uploader);
    }

    @Test
    void getLearnerById_found() {
        User learner = new User();
        learner.setId(1L);
        learner.setRole(Role.LEARNER);

        when(userRepository.findById(1L)).thenReturn(Optional.of(learner));

        Optional<User> result = learnerService.getLearnerById(1L);
        assertTrue(result.isPresent());
        assertEquals(Role.LEARNER, result.get().getRole());
    }

    @Test
    void getLearnerById_notLearner() {
        User user = new User();
        user.setId(1L);
        user.setRole(Role.ADMIN);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        Optional<User> result = learnerService.getLearnerById(1L);
        assertTrue(result.isEmpty());
    }

    @Test
    void getAllLearners() {
        User learner1 = new User(); learner1.setRole(Role.LEARNER);
        User learner2 = new User(); learner2.setRole(Role.LEARNER);
        User admin = new User(); admin.setRole(Role.ADMIN);

        when(userRepository.findAll()).thenReturn(Arrays.asList(learner1, learner2, admin));

        List<User> learners = learnerService.getAllLearners();
        assertEquals(2, learners.size());
        assertTrue(learners.stream().allMatch(u -> u.getRole() == Role.LEARNER));
    }

    @Test
    void updateLearner_successWithoutImage() {
        User learner = new User();
        learner.setId(1L);
        learner.setRole(Role.LEARNER);

        when(userRepository.findById(1L)).thenReturn(Optional.of(learner));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        ResponseEntity<?> response = learnerService.updateLearner(
                1L, "John", "Doe", "john@example.com", "123456", "Accra", "Learner desc", null
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertTrue((Boolean) body.get("success"));
        assertEquals("John", ((User) body.get("learner")).getFirstName());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void updateLearner_notFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = learnerService.updateLearner(
                1L, "John", "Doe", "john@example.com", "123456", "Accra", "Learner desc", null
        );

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertFalse((Boolean) body.get("success"));
        assertEquals("Learner not found", body.get("message"));
        verify(userRepository, never()).save(any());
    }

    @Test
    void updateLearner_withImage() throws IOException {
        User learner = new User();
        learner.setId(1L);
        learner.setRole(Role.LEARNER);

        MultipartFile mockFile = mock(MultipartFile.class);
        when(mockFile.isEmpty()).thenReturn(false);
        when(mockFile.getBytes()).thenReturn("dummyImage".getBytes());

        Map<String, Object> uploadResult = Map.of("secure_url", "http://cloudinary.com/image.jpg");
        when(uploader.upload(any(byte[].class), anyMap())).thenReturn(uploadResult);

        when(userRepository.findById(1L)).thenReturn(Optional.of(learner));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        ResponseEntity<?> response = learnerService.updateLearner(
                1L, "John", "Doe", "john@example.com", "123456", "Accra", "Learner desc", mockFile
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        User updatedLearner = (User) body.get("learner");
        assertEquals("http://cloudinary.com/image.jpg", updatedLearner.getProfileImageUrl());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void updateLearner_imageUploadFails() throws IOException {
        User learner = new User();
        learner.setId(1L);
        learner.setRole(Role.LEARNER);

        MultipartFile mockFile = mock(MultipartFile.class);
        when(mockFile.isEmpty()).thenReturn(false);
        when(mockFile.getBytes()).thenReturn("dummyImage".getBytes());

        when(uploader.upload(any(byte[].class), anyMap())).thenThrow(new IOException("Upload failed"));
        when(userRepository.findById(1L)).thenReturn(Optional.of(learner));

        ResponseEntity<?> response = learnerService.updateLearner(
                1L, "John", "Doe", "john@example.com", "123456", "Accra", "Learner desc", mockFile
        );

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertFalse((Boolean) body.get("success"));
        assertTrue(((String) body.get("message")).contains("Failed to upload image"));
    }

    @Test
    void deleteLearnerById_success() {
        User learner = new User();
        learner.setId(1L);
        learner.setRole(Role.LEARNER);

        when(userRepository.findById(1L)).thenReturn(Optional.of(learner));

        ResponseEntity<?> response = learnerService.deleteLearnerById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Learner deleted successfully", response.getBody());
        verify(userRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteLearnerById_notFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = learnerService.deleteLearnerById(1L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Learner not found or not a learner", response.getBody());
        verify(userRepository, never()).deleteById(any());
    }
}

