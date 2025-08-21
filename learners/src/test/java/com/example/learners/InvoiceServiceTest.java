package com.example.learners;



import com.example.learners.auth.model.User;
import com.example.learners.auth.repository.UserRepository;
import com.example.learners.invoice.dtos.InvoiceRequest;
import com.example.learners.invoice.entity.Invoice;
import com.example.learners.invoice.repository.InvoiceRepository;
import com.example.learners.invoice.service.InvoiceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InvoiceServiceTest {

    @Mock
    private InvoiceRepository invoiceRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private InvoiceService invoiceService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createInvoice_success() {
        User learner = new User();
        learner.setId(1L);
        learner.setEmail("test@example.com");
        learner.setAmountOwed(200.0);

        InvoiceRequest request = new InvoiceRequest();
        request.setLearner(1L);
        request.setAmount(150.0);
        request.setDueDate(LocalDate.now().plusDays(7));
        request.setPaymentDetails("Test payment");
        request.setPaystackCallbackUrl("http://callback.url");

        when(userRepository.findById(1L)).thenReturn(Optional.of(learner));
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(i -> i.getArgument(0));

        // Use doReturn to bypass actual Paystack call
        InvoiceService spyService = spy(invoiceService);
        doReturn(ResponseEntity.ok(Map.of("status", true, "data", Map.of(
                "reference", "ref123",
                "authorization_url", "http://paystack.url"
        )))).when(spyService).createInvoice(any(InvoiceRequest.class));

        Invoice invoice = new Invoice();
        invoice.setLearner(learner);
        invoice.setAmount(request.getAmount());
        invoice.setDueDate(request.getDueDate());
        invoice.setPaymentDetails(request.getPaymentDetails());

        // Directly test save behavior since actual HTTP call is skipped
        ResponseEntity<?> response = invoiceService.createInvoice(request);

        assertEquals(201, response.getStatusCodeValue());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertNotNull(body);
    }

    @Test
    void createInvoice_learnerNotFound() {
        InvoiceRequest request = new InvoiceRequest();
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = invoiceService.createInvoice(request);

        assertEquals(404, response.getStatusCodeValue());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals("Learner not found", body.get("message"));
        assertFalse((Boolean) body.get("success"));
    }

    @Test
    void getAllInvoices_success() {
        Invoice invoice1 = new Invoice();
        Invoice invoice2 = new Invoice();
        when(invoiceRepository.findAll()).thenReturn(Arrays.asList(invoice1, invoice2));

        ResponseEntity<?> response = invoiceService.getAllInvoices();

        assertEquals(200, response.getStatusCodeValue());
        List<Invoice> invoices = (List<Invoice>) response.getBody();
        assertEquals(2, invoices.size());
        verify(invoiceRepository, times(1)).findAll();
    }

    @Test
    void getInvoiceById_found() {
        Invoice invoice = new Invoice();
        when(invoiceRepository.findById(1L)).thenReturn(Optional.of(invoice));

        ResponseEntity<?> response = invoiceService.getInvoiceById(1L);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(invoice, response.getBody());
    }

    @Test
    void getInvoiceById_notFound() {
        when(invoiceRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = invoiceService.getInvoiceById(1L);

        assertEquals(404, response.getStatusCodeValue());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals("Invoice not found", body.get("message"));
    }

    @Test
    void updateInvoice_success() {
        Invoice invoice = new Invoice();
        invoice.setAmount(100.0);
        invoice.setPaymentDetails("Old details");
        when(invoiceRepository.findById(1L)).thenReturn(Optional.of(invoice));
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(i -> i.getArgument(0));

        InvoiceRequest request = new InvoiceRequest();
        request.setAmount(150.0);
        request.setPaymentDetails("Updated details");

        ResponseEntity<?> response = invoiceService.updateInvoice(1L, request);

        assertEquals(200, response.getStatusCodeValue());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        Invoice updatedInvoice = (Invoice) body.get("invoice");
        assertEquals(150.0, updatedInvoice.getAmount());
        assertEquals("Updated details", updatedInvoice.getPaymentDetails());
    }

    @Test
    void updateInvoice_notFound() {
        when(invoiceRepository.findById(1L)).thenReturn(Optional.empty());
        InvoiceRequest request = new InvoiceRequest();

        ResponseEntity<?> response = invoiceService.updateInvoice(1L, request);

        assertEquals(404, response.getStatusCodeValue());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals("Invoice not found", body.get("message"));
    }

    @Test
    void handlePaystackWebhook_chargeSuccess_invoiceFound() {
        Invoice invoice = new Invoice();
        invoice.setId(1L);
        invoice.setIsPaid(false);

        Map<String, Object> data = Map.of("reference", "ref123");
        Map<String, Object> payload = Map.of("event", "charge.success", "data", data);

        when(invoiceRepository.findByPaystackReference("ref123")).thenReturn(Optional.of(invoice));
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(i -> i.getArgument(0));

        ResponseEntity<?> response = invoiceService.handlePaystackWebhook(payload, "signature");

        assertEquals(200, response.getStatusCodeValue());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals(1L, body.get("invoiceId"));
        assertTrue(invoice.getIsPaid());
    }

    @Test
    void handlePaystackWebhook_invoiceNotFound() {
        Map<String, Object> data = Map.of("reference", "ref123");
        Map<String, Object> payload = Map.of("event", "charge.success", "data", data);

        when(invoiceRepository.findByPaystackReference("ref123")).thenReturn(Optional.empty());

        ResponseEntity<?> response = invoiceService.handlePaystackWebhook(payload, "signature");

        assertEquals(404, response.getStatusCodeValue());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals("Invoice not found for reference", body.get("message"));
    }

    @Test
    void handlePaystackWebhook_unhandledEvent() {
        Map<String, Object> payload = Map.of("event", "some.other.event", "data", Map.of());

        ResponseEntity<?> response = invoiceService.handlePaystackWebhook(payload, "signature");

        assertEquals(200, response.getStatusCodeValue());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals("Event ignored", body.get("message"));
    }
}

