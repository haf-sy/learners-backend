package com.example.learners;


import com.example.learners.auth.model.User;
import com.example.learners.auth.repository.UserRepository;
import com.example.learners.enrollment.Repository.EnrollmentRepository;
import com.example.learners.enrollment.dto.EnrollmentRequest;
import com.example.learners.enrollment.entity.Enrollment;
import com.example.learners.enrollment.service.EnrollmentService;
import com.example.learners.invoice.dtos.InvoiceRequest;
import com.example.learners.invoice.service.InvoiceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EnrollmentServiceTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private InvoiceService invoiceService;

    @InjectMocks
    private EnrollmentService enrollmentService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void enroll_success() {
        User learner = new User();
        learner.setId(1L);
        learner.setAmountOwed(200.0);

        EnrollmentRequest request = new EnrollmentRequest();
        request.setTrack("Java Track");
        request.setAmount(150.0);
        request.setPaystackCallbackUrl("http://callback.url");

        when(userRepository.findById(1L)).thenReturn(Optional.of(learner));

        ResponseEntity<?> invoiceResp = ResponseEntity.ok(Map.of("invoiceId", 123));
        Mockito.<ResponseEntity<?>>when(invoiceService.createInvoice(any(InvoiceRequest.class)))
                .thenReturn(invoiceResp);
        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(i -> i.getArgument(0));

        ResponseEntity<?> response = enrollmentService.enroll(request, 1L);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertTrue((Boolean) body.get("success"));
        assertEquals("Enrollment created, invoice initialized", body.get("message"));

        Enrollment savedEnrollment = (Enrollment) body.get("enrollment");
        assertEquals("Java Track", savedEnrollment.getTrack());
        assertEquals(150.0, savedEnrollment.getAmount());
        assertEquals("pending", savedEnrollment.getStatus());
        assertEquals(LocalDate.now().plusDays(7), savedEnrollment.getDueDate());

        verify(enrollmentRepository, times(1)).save(any(Enrollment.class));
        verify(invoiceService, times(1)).createInvoice(any(InvoiceRequest.class));
    }

    @Test
    void enroll_learnerNotFound() {
        EnrollmentRequest request = new EnrollmentRequest();
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = enrollmentService.enroll(request, 1L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertFalse((Boolean) body.get("success"));
        assertEquals("Learner not found", body.get("message"));

        verify(enrollmentRepository, never()).save(any());
        verify(invoiceService, never()).createInvoice(any());
    }

    @Test
    void getEnrollments_success() {
        User learner = new User();
        learner.setId(1L);

        Enrollment enrollment1 = new Enrollment();
        Enrollment enrollment2 = new Enrollment();

        when(userRepository.findById(1L)).thenReturn(Optional.of(learner));
        when(enrollmentRepository.findByLearner(learner)).thenReturn(Arrays.asList(enrollment1, enrollment2));

        ResponseEntity<?> response = enrollmentService.getEnrollments(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        List<Enrollment> enrollments = (List<Enrollment>) response.getBody();
        assertEquals(2, enrollments.size());

        verify(enrollmentRepository, times(1)).findByLearner(learner);
    }

    @Test
    void getEnrollments_learnerNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = enrollmentService.getEnrollments(1L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertFalse((Boolean) body.get("success"));
        assertEquals("Learner not found", body.get("message"));

        verify(enrollmentRepository, never()).findByLearner(any());
    }
}

