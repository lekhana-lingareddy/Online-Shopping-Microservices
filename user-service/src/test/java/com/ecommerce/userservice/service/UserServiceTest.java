package com.ecommerce.userservice.service;

import com.ecommerce.userservice.dto.UserResponse;
import com.ecommerce.userservice.entity.User;
import com.ecommerce.userservice.exception.EmailAlreadyExistsException;
import com.ecommerce.userservice.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository repository;

    @InjectMocks
    private UserService service;

    @Test
    void registerUser_hashesPasswordAndReturnsResponse() {
        User input = new User("Aarav Sharma", "aarav@example.com", "secret123", "9876543210", "Bengaluru", null);
        when(repository.existsByEmailIgnoreCase("aarav@example.com")).thenReturn(false);
        when(repository.save(any(User.class))).thenAnswer(inv -> {
            User saved = inv.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        UserResponse response = service.registerUser(input);

        assertEquals(1L, response.id());
        assertEquals("CUSTOMER", response.role());
        assertNotEquals("secret123", input.getPassword());
        assertTrue(input.getPassword().startsWith("$2a$"));
    }

    @Test
    void registerUser_throwsWhenEmailAlreadyExists() {
        User input = new User("Aarav Sharma", "aarav@example.com", "secret123", "9876543210", "Bengaluru", "CUSTOMER");
        when(repository.existsByEmailIgnoreCase("aarav@example.com")).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class, () -> service.registerUser(input));
    }
}
