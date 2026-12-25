package com.ecommerce.orderservice.service;

import com.ecommerce.orderservice.client.PaymentClient;
import com.ecommerce.orderservice.client.ProductClient;
import com.ecommerce.orderservice.client.UserClient;
import com.ecommerce.orderservice.dto.OrderRequest;
import com.ecommerce.orderservice.dto.PaymentRequestDto;
import com.ecommerce.orderservice.dto.PaymentResponseDto;
import com.ecommerce.orderservice.dto.ProductDto;
import com.ecommerce.orderservice.dto.UserDto;
import com.ecommerce.orderservice.entity.Order;
import com.ecommerce.orderservice.exception.ExternalServiceException;
import com.ecommerce.orderservice.exception.OrderNotFoundException;
import com.ecommerce.orderservice.repository.OrderRepository;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private static final Set<String> ALLOWED_STATUSES = Set.of(
            "PENDING", "CONFIRMED", "SHIPPED", "DELIVERED", "CANCELLED", "PAYMENT_FAILED"
    );

    private final OrderRepository orderRepository;
    private final UserClient userClient;
    private final ProductClient productClient;
    private final PaymentClient paymentClient;

    public OrderService(OrderRepository orderRepository,
                        UserClient userClient,
                        ProductClient productClient,
                        PaymentClient paymentClient) {
        this.orderRepository = orderRepository;
        this.userClient = userClient;
        this.productClient = productClient;
        this.paymentClient = paymentClient;
    }

    public Order placeOrder(OrderRequest request) {
        // 1. Verify user exists in User Service
        UserDto user = fetchUser(request.userId());
        log.info("Validated user {} ({})", user.id(), user.email());

        // 2. Fetch product details & validate stock in Product Service
        ProductDto product = fetchProduct(request.productId());
        if (product.quantity() < request.quantity()) {
            throw new ExternalServiceException(
                    HttpStatus.CONFLICT,
                    "Insufficient stock for product '" + product.name()
                            + "'. Requested: " + request.quantity()
                            + ", Available: " + product.quantity()
            );
        }

        // 3. Reserve/reduce stock before saving order
        reduceProductStock(product.id(), request.quantity());

        // 4. Create order with server-computed price (never trust client price)
        double unitPrice = product.price();
        double totalAmount = unitPrice * request.quantity();

        Order order = new Order();
        order.setUserId(user.id());
        order.setProductId(product.id());
        order.setProductName(product.name());
        order.setQuantity(request.quantity());
        order.setUnitPrice(unitPrice);
        order.setTotalAmount(totalAmount);
        order.setStatus("PENDING");
        order = orderRepository.save(order);

        // 5. Trigger simulated payment via Payment Service
        try {
            PaymentResponseDto payment = paymentClient.processPayment(new PaymentRequestDto(
                    order.getId(),
                    order.getUserId(),
                    order.getTotalAmount(),
                    request.paymentMethod(),
                    request.simulatePaymentFailure()
            ));
            order.setPaymentId(payment.id());
            order.setPaymentStatus(payment.status());

            if ("SUCCESS".equalsIgnoreCase(payment.status())) {
                order.setStatus("CONFIRMED");
            } else {
                order.setStatus("PAYMENT_FAILED");
                safeRestoreStock(order.getProductId(), order.getQuantity());
            }
        } catch (FeignException ex) {
            log.error("Payment Service call failed for order {}: {}", order.getId(), ex.getMessage());
            order.setPaymentStatus("FAILED");
            order.setStatus("PAYMENT_FAILED");
            safeRestoreStock(order.getProductId(), order.getQuantity());
        } catch (Exception ex) {
            log.error("Payment Service unavailable for order {}: {}", order.getId(), ex.getMessage());
            order.setPaymentStatus("UNAVAILABLE");
            order.setStatus("PAYMENT_FAILED");
            safeRestoreStock(order.getProductId(), order.getQuantity());
        }

        return orderRepository.save(order);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    public List<Order> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    public Order updateOrderStatus(Long id, String status) {
        String normalized = status.trim().toUpperCase();
        if (!ALLOWED_STATUSES.contains(normalized)) {
            throw new IllegalArgumentException(
                    "Invalid order status: " + status + ". Allowed values: " + ALLOWED_STATUSES
            );
        }

        Order order = getOrderById(id);
        String previousStatus = order.getStatus();
        order.setStatus(normalized);

        // Compensating action: restore stock if an active order is cancelled
        if ("CANCELLED".equals(normalized)
                && ("PENDING".equals(previousStatus) || "CONFIRMED".equals(previousStatus))) {
            safeRestoreStock(order.getProductId(), order.getQuantity());
        }

        return orderRepository.save(order);
    }

    public void deleteOrder(Long id) {
        Order order = getOrderById(id);
        orderRepository.delete(order);
    }

    private UserDto fetchUser(Long userId) {
        try {
            return userClient.getUserById(userId);
        } catch (FeignException.NotFound ex) {
            throw new ExternalServiceException(HttpStatus.NOT_FOUND, "User not found with ID: " + userId);
        } catch (Exception ex) {
            throw new ExternalServiceException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to reach User Service: " + ex.getMessage()
            );
        }
    }

    private ProductDto fetchProduct(Long productId) {
        try {
            return productClient.getProductById(productId);
        } catch (FeignException.NotFound ex) {
            throw new ExternalServiceException(HttpStatus.NOT_FOUND, "Product not found with ID: " + productId);
        } catch (Exception ex) {
            throw new ExternalServiceException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to reach Product Service: " + ex.getMessage()
            );
        }
    }

    private void reduceProductStock(Long productId, int quantity) {
        try {
            productClient.reduceStock(productId, quantity);
        } catch (FeignException.Conflict ex) {
            throw new ExternalServiceException(
                    HttpStatus.CONFLICT,
                    "Insufficient stock for product ID: " + productId
            );
        } catch (Exception ex) {
            throw new ExternalServiceException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Failed to reserve stock in Product Service: " + ex.getMessage()
            );
        }
    }

    private void safeRestoreStock(Long productId, int quantity) {
        try {
            productClient.restoreStock(productId, quantity);
            log.info("Restored {} units of stock for product ID {}", quantity, productId);
        } catch (Exception ex) {
            log.error("Failed to restore stock for product ID {}: {}", productId, ex.getMessage());
        }
    }
}
