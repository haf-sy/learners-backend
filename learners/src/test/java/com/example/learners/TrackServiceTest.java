package com.example.learners;





import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;
import com.example.learners.track.model.Track;
import com.example.learners.track.repository.TrackRepository;
import com.example.learners.track.service.TrackService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TrackServiceTest {

    @Mock
    private TrackRepository trackRepository;

    @Mock
    private Cloudinary cloudinary;

    @Mock
    private Uploader uploader;

    @InjectMocks
    private TrackService trackService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // Ensure cloudinary.uploader() returns our mock uploader
        when(cloudinary.uploader()).thenReturn(uploader);
    }

    @Test
    void createTrack_withoutImage() throws IOException {
        when(trackRepository.save(any(Track.class))).thenAnswer(i -> i.getArgument(0));

        Track result = trackService.createTrack("Java", 100.0, "John Doe", "4 weeks", "Desc", null);

        assertNotNull(result);
        assertEquals("Java", result.getName());
        assertNull(result.getImage());
        verify(trackRepository, times(1)).save(any(Track.class));
    }

    @Test
    void createTrack_withImage() throws IOException {
        MultipartFile mockFile = mock(MultipartFile.class);
        when(mockFile.isEmpty()).thenReturn(false);
        when(mockFile.getBytes()).thenReturn("image-data".getBytes());

        Map<String, Object> uploadResult = Map.of("secure_url", "http://cloudinary.com/track.jpg");
        when(uploader.upload(any(byte[].class), anyMap())).thenReturn(uploadResult);
        when(trackRepository.save(any(Track.class))).thenAnswer(i -> i.getArgument(0));

        Track result = trackService.createTrack("Java", 100.0, "John Doe", "4 weeks", "Desc", mockFile);

        assertNotNull(result.getImage());
        assertEquals("http://cloudinary.com/track.jpg", result.getImage());
        verify(trackRepository, times(1)).save(any(Track.class));
    }

    @Test
    void getAllTracks() {
        Track t1 = new Track();
        Track t2 = new Track();
        when(trackRepository.findAll()).thenReturn(Arrays.asList(t1, t2));

        List<Track> tracks = trackService.getAllTracks();
        assertEquals(2, tracks.size());
    }

    @Test
    void getTrackById_found() {
        Track t = new Track();
        when(trackRepository.findById(1L)).thenReturn(Optional.of(t));

        Optional<Track> result = trackService.getTrackById(1L);
        assertTrue(result.isPresent());
    }

    @Test
    void getTrackById_notFound() {
        when(trackRepository.findById(1L)).thenReturn(Optional.empty());

        Optional<Track> result = trackService.getTrackById(1L);
        assertTrue(result.isEmpty());
    }

    @Test
    void updateTrack_withoutImage() throws IOException {
        Track track = new Track();
        track.setName("Old Name");

        when(trackRepository.findById(1L)).thenReturn(Optional.of(track));
        when(trackRepository.save(any(Track.class))).thenAnswer(i -> i.getArgument(0));

        Track updated = trackService.updateTrack(1L, "New Name", 200.0, "Jane", "6 weeks", "Updated Desc", null);

        assertEquals("New Name", updated.getName());
        assertNull(updated.getImage());
    }

    @Test
    void updateTrack_withImage() throws IOException {
        Track track = new Track();

        MultipartFile mockFile = mock(MultipartFile.class);
        when(mockFile.isEmpty()).thenReturn(false);
        when(mockFile.getBytes()).thenReturn("image-data".getBytes());

        Map<String, Object> uploadResult = Map.of("secure_url", "http://cloudinary.com/track.jpg");
        when(uploader.upload(any(byte[].class), anyMap())).thenReturn(uploadResult);
        when(trackRepository.findById(1L)).thenReturn(Optional.of(track));
        when(trackRepository.save(any(Track.class))).thenAnswer(i -> i.getArgument(0));

        Track updated = trackService.updateTrack(1L, "New Name", 200.0, "Jane", "6 weeks", "Updated Desc", mockFile);

        assertEquals("http://cloudinary.com/track.jpg", updated.getImage());
        assertEquals("New Name", updated.getName());
    }

    @Test
    void deleteTrack_success() {
        when(trackRepository.existsById(1L)).thenReturn(true);
        boolean result = trackService.deleteTrack(1L);
        assertTrue(result);
        verify(trackRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteTrack_notFound() {
        when(trackRepository.existsById(1L)).thenReturn(false);
        boolean result = trackService.deleteTrack(1L);
        assertFalse(result);
        verify(trackRepository, never()).deleteById(any());
    }

    @Test
    void getRatingsForTrack_returnsList() {
        Object ratings = trackService.getRatingsForTrack(1L);
        assertTrue(ratings instanceof List);
    }
}


