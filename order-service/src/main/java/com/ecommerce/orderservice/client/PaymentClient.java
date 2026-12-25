package com.ecommerce.orderservice.client;

import com.ecommerce.orderservice.dto.PaymentRequestDto;
import com.ecommerce.orderservice.dto.PaymentResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "payment-service", url = "${clients.payment-service.url:}")
public interface PaymentClient {

    @PostMapping("/api/payments")
    PaymentResponseDto processPayment(@RequestBody PaymentRequestDto request);
}
