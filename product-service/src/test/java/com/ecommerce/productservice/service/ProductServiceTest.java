package com.ecommerce.productservice.service;

import com.ecommerce.productservice.entity.Product;
import com.ecommerce.productservice.exception.InsufficientStockException;
import com.ecommerce.productservice.exception.ProductNotFoundException;
import com.ecommerce.productservice.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository repository;

    @InjectMocks
    private ProductService service;

    @Test
    void reduceStock_decreasesQuantityWhenAvailable() {
        Product laptop = new Product("Laptop", "Dell Inspiron", 55000, 10, "Electronics");
        laptop.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(laptop));
        when(repository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product updated = service.reduceStock(1L, 3);

        assertEquals(7, updated.getQuantity());
    }

    @Test
    void reduceStock_throwsWhenInsufficientStock() {
        Product laptop = new Product("Laptop", "Dell Inspiron", 55000, 2, "Electronics");
        laptop.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(laptop));

        assertThrows(InsufficientStockException.class, () -> service.reduceStock(1L, 5));
    }

    @Test
    void getProductById_throwsWhenNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> service.getProductById(99L));
    }
}
