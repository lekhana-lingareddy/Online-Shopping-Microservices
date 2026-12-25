package com.ecommerce.userservice.service;

import com.ecommerce.userservice.dto.UserResponse;
import com.ecommerce.userservice.dto.UserUpdateRequest;
import com.ecommerce.userservice.entity.User;
import com.ecommerce.userservice.exception.EmailAlreadyExistsException;
import com.ecommerce.userservice.exception.UserNotFoundException;
import com.ecommerce.userservice.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository repository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public UserResponse registerUser(User user) {
        if (repository.existsByEmailIgnoreCase(user.getEmail())) {
            throw new EmailAlreadyExistsException(user.getEmail());
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (user.getRole() == null || user.getRole().isBlank()) {
            user.setRole("CUSTOMER");
        }
        return toResponse(repository.save(user));
    }

    public List<UserResponse> getAllUsers() {
        return repository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public UserResponse getUserById(Long id) {
        return toResponse(findEntityById(id));
    }

    public UserResponse updateUser(Long id, UserUpdateRequest updated) {
        User existing = findEntityById(id);
        boolean emailChanged = !existing.getEmail().equalsIgnoreCase(updated.email());
        if (emailChanged && repository.existsByEmailIgnoreCase(updated.email())) {
            throw new EmailAlreadyExistsException(updated.email());
        }
        existing.setFullName(updated.fullName());
        existing.setEmail(updated.email());
        existing.setPhone(updated.phone());
        existing.setAddress(updated.address());
        if (updated.role() != null && !updated.role().isBlank()) {
            existing.setRole(updated.role());
        }
        return toResponse(repository.save(existing));
    }

    public void deleteUser(Long id) {
        User existing = findEntityById(id);
        repository.delete(existing);
    }

    private User findEntityById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getAddress(),
                user.getRole(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
