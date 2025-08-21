package com.example.learners.enrollment.service;

import com.example.learners.auth.model.User;
import com.example.learners.auth.repository.UserRepository;
import com.example.learners.enrollment.Repository.EnrollmentRepository;
import com.example.learners.enrollment.dto.EnrollmentRequest;
import com.example.learners.enrollment.entity.Enrollment;
import com.example.learners.invoice.dtos.InvoiceRequest;
import com.example.learners.invoice.entity.Invoice;
import com.example.learners.invoice.service.InvoiceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import java.util.Map;


@Service

public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final InvoiceService invoiceService;
    public EnrollmentService(EnrollmentRepository enrollmentRepository, UserRepository userRepository, InvoiceService invoiceService){
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
        this.invoiceService = invoiceService;
    }

    public ResponseEntity<?> enroll(EnrollmentRequest request, Long learnerId) {
        Optional<User> learnerOpt = userRepository.findById(learnerId);
        if (learnerOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", "Learner not found"));
        }

        User learner = learnerOpt.get();
        Double amount = request.getAmount() != null ? request.getAmount() : learner.getAmountOwed();

        // 1. Create enrollment
        Enrollment enrollment = new Enrollment();
        enrollment.setLearner(learner);
        enrollment.setTrack(request.getTrack());
        enrollment.setAmount(amount);
        enrollment.setStatus("pending");
        enrollment.setDueDate(LocalDate.now().plusDays(7));

        enrollmentRepository.save(enrollment);

        // 2. Build InvoiceRequest
        InvoiceRequest invoiceRequest = new InvoiceRequest();
        invoiceRequest.setLearner(learner.getId());
        invoiceRequest.setAmount(amount);
        invoiceRequest.setDueDate(enrollment.getDueDate());
        invoiceRequest.setPaystackCallbackUrl(request.getPaystackCallbackUrl());
        invoiceRequest.setPaymentDetails("Enrollment payment for track: " + request.getTrack());

        // 3. Call invoice service
        ResponseEntity<?> invoiceResponse = invoiceService.createInvoice(invoiceRequest);

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "success", true,
                "message", "Enrollment created, invoice initialized",
                "enrollment", enrollment,
                "invoiceResponse", invoiceResponse.getBody()
        ));
    }

    public ResponseEntity<?> getEnrollments(Long learnerId) {
        Optional<User> learnerOpt = userRepository.findById(learnerId);
        if (learnerOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", "Learner not found"));
        }
        List<Enrollment> enrollments = enrollmentRepository.findByLearner(learnerOpt.get());
        return ResponseEntity.ok(enrollments);
    }

}

