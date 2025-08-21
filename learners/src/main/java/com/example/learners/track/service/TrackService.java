package com.example.learners.track.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.example.learners.track.model.Track;
import com.example.learners.track.repository.TrackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class TrackService {

    private final TrackRepository trackRepository;
    private final Cloudinary cloudinary;

    @Autowired
    public TrackService(TrackRepository trackRepository, Cloudinary cloudinary) {
        this.trackRepository = trackRepository;
        this.cloudinary = cloudinary;
    }

    public Track createTrack(String name, Double price, String instructor, String duration, String description, MultipartFile imageFile) throws IOException {
        Track track = new Track();
        track.setName(name);
        track.setPrice(price);
        track.setInstructor(instructor);
        track.setDuration(duration);
        track.setDescription(description);

        if (imageFile != null && !imageFile.isEmpty()) {
            Map uploadResult = cloudinary.uploader().upload(imageFile.getBytes(), ObjectUtils.emptyMap());
            track.setImage((String) uploadResult.get("secure_url"));
        }

        return trackRepository.save(track);
    }

    public List<Track> getAllTracks() {
        return trackRepository.findAll();
    }

    public Optional<Track> getTrackById(Long id) {
        return trackRepository.findById(id);
    }

    public Track updateTrack(Long id, String name, Double price, String instructor, String duration, String description, MultipartFile imageFile) throws IOException {
        Track track = trackRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Track not found"));

        track.setName(name);
        track.setPrice(price);
        track.setInstructor(instructor);
        track.setDuration(duration);
        track.setDescription(description);

        if (imageFile != null && !imageFile.isEmpty()) {
            Map uploadResult = cloudinary.uploader().upload(imageFile.getBytes(), ObjectUtils.emptyMap());
            track.setImage((String) uploadResult.get("secure_url"));
        }

        return trackRepository.save(track);
    }

    public boolean deleteTrack(Long id) {
        if (trackRepository.existsById(id)) {
            trackRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public Object getRatingsForTrack(Long id) {
        return List.of(); // to be replaced with actual ratings
    }
}
