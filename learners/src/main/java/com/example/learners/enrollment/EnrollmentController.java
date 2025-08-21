package com.example.learners.enrollment;


import com.example.learners.enrollment.dto.EnrollmentRequest;
import com.example.learners.enrollment.dto.EnrollmentResponse;
import com.example.learners.enrollment.service.EnrollmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    @Autowired
    private EnrollmentService enrollmentService;

    @PostMapping("/enrollToTrack/{learnerId}")
    public ResponseEntity<?> enrollToTrack(@RequestBody EnrollmentRequest request,
                                           @PathVariable Long learnerId) {
        return enrollmentService.enroll(request, learnerId);
    }


    @GetMapping("/{learnerId}")
    public ResponseEntity<?> getEnrollments(@PathVariable Long learnerId) {
        return enrollmentService.getEnrollments(learnerId);
    }
}
