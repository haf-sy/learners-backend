package com.example.learners;




import com.example.learners.course.model.Course;
import com.example.learners.course.repository.CourseRepository;
import com.example.learners.course.service.CourseService;
import com.example.learners.shared.service.CloudinaryService;
import com.example.learners.track.model.Track;
import com.example.learners.track.repository.TrackRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private TrackRepository trackRepository;

    @Mock
    private CloudinaryService cloudinaryService;

    @InjectMocks
    private CourseService courseService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createCourse_success() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        Track track = new Track();
        track.setId(1L);

        when(trackRepository.findById(1L)).thenReturn(Optional.of(track));
        when(cloudinaryService.uploadImage(file)).thenReturn("http://image.url");
        when(courseRepository.save(any(Course.class))).thenAnswer(i -> i.getArgument(0));

        ResponseEntity<?> response = courseService.createCourse("Java 101", "Learn Java", 1L, file);

        assertEquals(200, response.getStatusCodeValue());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertTrue((Boolean) body.get("success"));
        assertEquals("Course created successfully", body.get("message"));

        verify(courseRepository, times(1)).save(any(Course.class));
        verify(cloudinaryService, times(1)).uploadImage(file);
    }


    @Test
    void updateCourse_success_withImage() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(false);

        Course course = new Course();
        course.setId(1L);
        Track oldTrack = new Track();
        oldTrack.setId(2L);
        course.setTrack(oldTrack);

        Track newTrack = new Track();
        newTrack.setId(3L);

        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(trackRepository.findById(3L)).thenReturn(Optional.of(newTrack));
        when(cloudinaryService.uploadImage(file)).thenReturn("http://new.image.url");
        when(courseRepository.save(any(Course.class))).thenAnswer(i -> i.getArgument(0));

        Course updated = courseService.updateCourse(1L, "New Title", "New Desc", 3L, file);

        assertEquals("New Title", updated.getTitle());
        assertEquals("New Desc", updated.getDescription());
        assertEquals("http://new.image.url", updated.getImagePath());
        assertEquals(newTrack, updated.getTrack());
    }

    @Test
    void updateCourse_courseNotFound() {
        when(courseRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> courseService.updateCourse(1L, "Title", "Desc", 1L, null));

        assertEquals("Course not found", exception.getMessage());
    }

    @Test
    void getAllCourses_success() {
        Course course1 = new Course();
        Course course2 = new Course();
        when(courseRepository.findAll()).thenReturn(Arrays.asList(course1, course2));

        List<Course> courses = courseService.getAllCourses();
        assertEquals(2, courses.size());
        verify(courseRepository, times(1)).findAll();
    }

    @Test
    void getCourseById_success() {
        Course course = new Course();
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));

        Optional<Course> result = courseService.getCourseById(1L);
        assertTrue(result.isPresent());
        assertEquals(course, result.get());
    }

    @Test
    void deleteCourseById_success() {
        when(courseRepository.existsById(1L)).thenReturn(true);
        boolean result = courseService.deleteCourseById(1L);

        assertTrue(result);
        verify(courseRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteCourseById_notFound() {
        when(courseRepository.existsById(1L)).thenReturn(false);
        boolean result = courseService.deleteCourseById(1L);

        assertFalse(result);
        verify(courseRepository, never()).deleteById(1L);
    }
}

