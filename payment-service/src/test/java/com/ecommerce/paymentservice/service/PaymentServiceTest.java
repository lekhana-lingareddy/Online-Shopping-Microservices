package com.ecommerce.paymentservice.service;

import com.ecommerce.paymentservice.dto.PaymentRequest;
import com.ecommerce.paymentservice.entity.Payment;
import com.ecommerce.paymentservice.repository.PaymentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository repository;

    @InjectMocks
    private PaymentService service;

    @Test
    void processPayment_returnsSuccessForValidRequest() {
        PaymentRequest req = new PaymentRequest(1L, 1L, 55000.0, "upi", false);
        when(repository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));

        Payment result = service.processPayment(req);

        assertEquals("SUCCESS", result.getStatus());
        assertEquals("UPI", result.getPaymentMethod());
        assertTrue(result.getTransactionReference().startsWith("TXN-"));
    }

    @Test
    void processPayment_supportsSimulatedFailure() {
        PaymentRequest req = new PaymentRequest(1L, 1L, 55000.0, "CREDIT_CARD", true);
        when(repository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));

        Payment result = service.processPayment(req);

        assertEquals("FAILED", result.getStatus());
    }
}
