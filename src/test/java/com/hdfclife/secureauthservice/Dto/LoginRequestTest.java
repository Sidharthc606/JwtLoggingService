package com.hdfclife.secureauthservice.Dto;

import com.hdfclife.secureauthservice.dto.LoginRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.ConstraintViolation;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class LoginRequestTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void testAllArgsConstructorAndGetters() {
        LoginRequest request = new LoginRequest("user123", "securePass1!");
        assertEquals("user123", request.getUserId());
        assertEquals("securePass1!", request.getPassword());
    }

    @Test
    void testNoArgsConstructorAndSetters() {
        LoginRequest request = new LoginRequest();
        request.setUserId("user456");
        request.setPassword("pass@123");
        assertEquals("user456", request.getUserId());
        assertEquals("pass@123", request.getPassword());
    }

    @Test
    void testValidationFailsWhenBlank() {
        LoginRequest request = new LoginRequest("", ""); // blank fields
        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(request);

        assertEquals(2, violations.size());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("User ID cannot be blank")));
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Password cannot be blank")));
    }

    @Test
    void testValidationPasses() {
        LoginRequest request = new LoginRequest("user123", "securePass1!");
        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(request);
        assertTrue(violations.isEmpty());
    }
}

