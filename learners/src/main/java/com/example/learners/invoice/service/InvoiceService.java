package com.example.learners.invoice.service;

import com.example.learners.auth.model.User;
import com.example.learners.auth.repository.UserRepository;
import com.example.learners.invoice.dtos.InvoiceRequest;
import com.example.learners.invoice.entity.Invoice;
import com.example.learners.invoice.repository.InvoiceRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class InvoiceService {

    @Value("${paystack.secret.key}")
    private String paystackSecretKey;

    private final InvoiceRepository invoiceRepository;
    private final UserRepository userRepository;

    public InvoiceService(InvoiceRepository invoiceRepository, UserRepository userRepository) {
        this.invoiceRepository = invoiceRepository;
        this.userRepository = userRepository;
    }

    public ResponseEntity<?> createInvoice(InvoiceRequest request) {
        Optional<User> learnerOpt = userRepository.findById(request.getLearner());
        if (learnerOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", "Learner not found"));
        }

        User learner = learnerOpt.get();

        //  Explicit amount in USD or fallback to learner's owed amount
        Double amount = request.getAmount() != null ? request.getAmount() : learner.getAmountOwed();
        LocalDate dueDate = request.getDueDate() != null ? request.getDueDate() : LocalDate.now().plusDays(7);

        Invoice invoice = new Invoice();
        invoice.setLearner(learner);
        invoice.setAmount(amount);
        invoice.setDueDate(dueDate);
        invoice.setPaymentDetails(request.getPaymentDetails());
        invoice.setIsPaid(request.getIsPaid() != null ? request.getIsPaid() : false); // default unpaid
        invoice.setPaystackCallbackUrl(request.getPaystackCallbackUrl());

        // Paystack Integration
        try {
            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(paystackSecretKey);

            Map<String, Object> body = new HashMap<>();
            body.put("email", learner.getEmail());
            body.put("amount", (int) (amount * 100)); // kobo
            body.put("callback_url", request.getPaystackCallbackUrl());

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            ResponseEntity<Map> paystackResponse = restTemplate.postForEntity(
                    "https://api.paystack.co/transaction/initialize", entity, Map.class
            );

            if (paystackResponse.getStatusCode() == HttpStatus.OK &&
                    Boolean.TRUE.equals(paystackResponse.getBody().get("status"))) {

                Map<String, Object> data = (Map<String, Object>) paystackResponse.getBody().get("data");
                invoice.setPaystackReference((String) data.get("reference"));
                invoice.setPaystackPaymentUrl((String) data.get("authorization_url"));

            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("success", false, "message", "Paystack initialization failed"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Error connecting to Paystack: " + e.getMessage()));
        }

        invoiceRepository.save(invoice);

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "success", true,
                "message", "Invoice created successfully",
                "invoice", invoice
        ));
    }

    public ResponseEntity<?> getAllInvoices() {
        return ResponseEntity.ok(invoiceRepository.findAll());
    }

    public ResponseEntity<?> getInvoiceById(Long id) {
        Optional<Invoice> invoice = invoiceRepository.findById(id);
        if (invoice.isPresent()) {
            return ResponseEntity.ok(invoice.get());
        } else {
            return ResponseEntity.status(404).body(
                    Map.of(
                            "success", false,
                            "message", "Invoice not found"
                    )
            );
        }
    }

    public ResponseEntity<?> updateInvoice(Long id, InvoiceRequest request) {
        Optional<Invoice> invoiceOpt = invoiceRepository.findById(id);
        if (invoiceOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", "Invoice not found"));
        }

        Invoice invoice = invoiceOpt.get();

        if (request.getAmount() != null) invoice.setAmount(request.getAmount());
        if (request.getDueDate() != null) invoice.setDueDate(request.getDueDate());
        if (request.getPaymentDetails() != null) invoice.setPaymentDetails(request.getPaymentDetails());
        if (request.getIsPaid() != null) invoice.setIsPaid(request.getIsPaid());


        invoiceRepository.save(invoice);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Invoice updated successfully",
                "invoice", invoice
        ));
    }
    public ResponseEntity<?> handlePaystackWebhook(Map<String, Object> payload, String signature) {
        try {
            // Extract event type and data directly (no signature validation)
            String event = (String) payload.get("event");
            Map<String, Object> data = (Map<String, Object>) payload.get("data");

            if ("charge.success".equals(event)) {
                String reference = (String) data.get("reference");

                Optional<Invoice> invoiceOpt = invoiceRepository.findByPaystackReference(reference);
                if (invoiceOpt.isPresent()) {
                    Invoice invoice = invoiceOpt.get();
                    invoice.setIsPaid(true);
                    invoiceRepository.save(invoice);

                    return ResponseEntity.ok(Map.of(
                            "success", true,
                            "message", "Invoice marked as paid",
                            "invoiceId", invoice.getId()
                    ));
                } else {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(Map.of("success", false, "message", "Invoice not found for reference"));
                }
            }

            // Ignore unhandled events
            return ResponseEntity.ok(Map.of("success", true, "message", "Event ignored"));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Error handling webhook: " + e.getMessage()));
        }
    }

    //  Helper method for HMAC SHA512
    private String hmacSha512(String data, String secret) throws Exception {
        Mac sha512_HMAC = Mac.getInstance("HmacSHA512");
        SecretKeySpec secret_key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA512");
        sha512_HMAC.init(secret_key);

        byte[] hashBytes = sha512_HMAC.doFinal(data.getBytes(StandardCharsets.UTF_8));
        StringBuilder result = new StringBuilder();
        for (byte b : hashBytes) {
            result.append(String.format("%02x", b));
        }
        return result.toString();
    }
}



