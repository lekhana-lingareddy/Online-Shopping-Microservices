package com.ecommerce.orderservice.service;

import com.ecommerce.orderservice.client.PaymentClient;
import com.ecommerce.orderservice.client.ProductClient;
import com.ecommerce.orderservice.client.UserClient;
import com.ecommerce.orderservice.dto.*;
import com.ecommerce.orderservice.entity.Order;
import com.ecommerce.orderservice.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private UserClient userClient;
    @Mock
    private ProductClient productClient;
    @Mock
    private PaymentClient paymentClient;

    @InjectMocks
    private OrderService orderService;

    @Test
    void placeOrder_confirmsOrderWhenPaymentSucceeds() {
        when(userClient.getUserById(1L))
                .thenReturn(new UserDto(1L, "Aarav", "aarav@example.com", "9876543210", "Bengaluru", "CUSTOMER"));
        when(productClient.getProductById(1L))
                .thenReturn(new ProductDto(1L, "Laptop", "Dell", 55000.0, 10, "Electronics"));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            if (o.getId() == null) {
                o.setId(10L);
            }
            return o;
        });
        when(paymentClient.processPayment(any(PaymentRequestDto.class)))
                .thenReturn(new PaymentResponseDto(100L, 10L, 1L, 110000.0, "UPI", "TXN-123456", "SUCCESS", "OK"));

        Order result = orderService.placeOrder(new OrderRequest(1L, 1L, 2, "UPI", false));

        assertEquals("CONFIRMED", result.getStatus());
        assertEquals(110000.0, result.getTotalAmount());
        assertEquals(100L, result.getPaymentId());
        verify(productClient).reduceStock(1L, 2);
        verify(productClient, never()).restoreStock(anyLong(), anyInt());
    }

    @Test
    void placeOrder_restoresStockWhenPaymentFails() {
        when(userClient.getUserById(1L))
                .thenReturn(new UserDto(1L, "Aarav", "aarav@example.com", "9876543210", "Bengaluru", "CUSTOMER"));
        when(productClient.getProductById(1L))
                .thenReturn(new ProductDto(1L, "Laptop", "Dell", 55000.0, 10, "Electronics"));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            if (o.getId() == null) {
                o.setId(11L);
            }
            return o;
        });
        when(paymentClient.processPayment(any(PaymentRequestDto.class)))
                .thenReturn(new PaymentResponseDto(101L, 11L, 1L, 55000.0, "CREDIT_CARD", "TXN-FAIL", "FAILED", "Failed"));

        Order result = orderService.placeOrder(new OrderRequest(1L, 1L, 1, "CREDIT_CARD", true));

        assertEquals("PAYMENT_FAILED", result.getStatus());
        verify(productClient).reduceStock(1L, 1);
        verify(productClient).restoreStock(1L, 1);
    }
}
