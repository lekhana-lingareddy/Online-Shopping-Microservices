package com.ecommerce.paymentservice.service;

import com.ecommerce.paymentservice.dto.PaymentRequest;
import com.ecommerce.paymentservice.entity.Payment;
import com.ecommerce.paymentservice.exception.PaymentNotFoundException;
import com.ecommerce.paymentservice.repository.PaymentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class PaymentService {

    private static final Set<String> ALLOWED_METHODS = Set.of(
            "UPI", "CREDIT_CARD", "DEBIT_CARD", "NET_BANKING", "COD", "WALLET"
    );

    private final PaymentRepository repository;

    public PaymentService(PaymentRepository repository) {
        this.repository = repository;
    }

    public Payment processPayment(PaymentRequest request) {
        String normalizedMethod = request.paymentMethod().trim().toUpperCase();
        if (!ALLOWED_METHODS.contains(normalizedMethod)) {
            throw new IllegalArgumentException(
                    "Unsupported payment method: " + request.paymentMethod()
                            + ". Allowed values: " + ALLOWED_METHODS
            );
        }

        boolean shouldFail = Boolean.TRUE.equals(request.simulateFailure());
        String status = shouldFail ? "FAILED" : "SUCCESS";
        String message = shouldFail
                ? "Simulated payment failure triggered for testing"
                : ("COD".equals(normalizedMethod)
                    ? "Cash on Delivery confirmed (simulated)"
                    : "Simulated payment processed successfully via " + normalizedMethod);

        String txRef = "TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();

        Payment payment = new Payment(
                request.orderId(),
                request.userId(),
                request.amount(),
                normalizedMethod,
                txRef,
                status,
                message
        );
        return repository.save(payment);
    }

    public List<Payment> getAllPayments() {
        return repository.findAll();
    }

    public Payment getPaymentById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new PaymentNotFoundException(id));
    }

    public List<Payment> getPaymentsByOrderId(Long orderId) {
        return repository.findByOrderId(orderId);
    }

    public List<Payment> getPaymentsByUserId(Long userId) {
        return repository.findByUserId(userId);
    }
}
