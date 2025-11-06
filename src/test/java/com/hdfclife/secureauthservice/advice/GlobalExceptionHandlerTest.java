package com.hdfclife.secureauthservice.advice;

import com.hdfclife.secureauthservice.dto.ApiErrorResponse;
import com.hdfclife.secureauthservice.exception.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private WebRequest webRequest;
    private MockHttpServletRequest servletRequest;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        servletRequest = new MockHttpServletRequest();
        webRequest = new ServletWebRequest(servletRequest);
    }

    @SuppressWarnings("unchecked")
    @Test
    void testHandleUserIdAlreadyExistsException() {
        UserIdAlreadyExistsException ex =
                new UserIdAlreadyExistsException("john123", "someValue", java.util.List.of("john456", "john789"));
        ResponseEntity<Object> response = handler.handleUserIdAlreadyExistsException(ex, webRequest);
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertNotNull(body);
        assertEquals("UserId Conflict", body.get("error"));
        assertEquals(ex.getMessage(), body.get("message"));
        assertEquals(java.util.List.of("john456", "john789"), body.get("suggestions"));
    }

    @Test
    void testHandleInvalidRefreshTokenException() {
        InvalidRefreshTokenException ex = new InvalidRefreshTokenException("Invalid refresh");
        ResponseEntity<ApiErrorResponse> response = handler.handleInvalidRefreshToken(ex, servletRequest);
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Unauthorized", response.getBody().getError());
        assertEquals("Invalid refresh", response.getBody().getMessage());
    }

    @Test
    void testHandleBadCredentials() {
        BadCredentialsException ex = new BadCredentialsException("Bad creds");
        ResponseEntity<ApiErrorResponse> response = handler.handleBadCredentials(ex, servletRequest);
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Invalid username or password", response.getBody().getMessage());
    }

    @Test
    void testHandleUserNotFound() {
        UserNotFoundException ex = new UserNotFoundException("User not found");
        ResponseEntity<ApiErrorResponse> response = handler.handleUserNotFound(ex, servletRequest);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("User Not Found", response.getBody().getError());
    }

    @Test
    void testHandleValidationExceptions() {
        org.springframework.validation.BindingResult bindingResult = mock(org.springframework.validation.BindingResult.class);
        org.springframework.validation.FieldError fieldError = mock(org.springframework.validation.FieldError.class);
        when(fieldError.getField()).thenReturn("email");
        when(fieldError.getDefaultMessage()).thenReturn("must not be blank");
        when(bindingResult.getFieldErrors()).thenReturn(java.util.List.of(fieldError));
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);
        ResponseEntity<ApiErrorResponse> response = handler.handleValidationExceptions(ex, servletRequest);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().contains("must not be blank"));
    }

    @Test
    void testHandleNoHandlerFoundException() {
        NoResourceFoundException ex = new NoResourceFoundException(HttpMethod.GET, "/test");
        ResponseEntity<ApiErrorResponse> response = handler.handleNoHandlerFoundException(ex, webRequest);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Not Found", response.getBody().getError());
        assertEquals("The requested URL was not found on this server", response.getBody().getMessage());
    }

    @Test
    void testHandleMethodNotSupported() {
        HttpRequestMethodNotSupportedException ex = new HttpRequestMethodNotSupportedException("POST", java.util.List.of("GET", "PUT"));
        ResponseEntity<ApiErrorResponse> response = handler.handleMethodNotSupported(ex, webRequest);
        assertEquals(HttpStatus.METHOD_NOT_ALLOWED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().contains("GET"));
    }

    @Test
    void testHandleHttpMessageNotReadable() {
        HttpMessageNotReadableException ex = new HttpMessageNotReadableException("Malformed");
        ResponseEntity<ApiErrorResponse> response = handler.handleHttpMessageNotReadable(ex, webRequest);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Bad Request", response.getBody().getError());
        assertEquals("Request body is missing or malformed", response.getBody().getMessage());
    }

    @Test
    void testHandleRateLimitExceeded() {
        RateLimitExceededException ex = new RateLimitExceededException("Too many requests", 30);
        ResponseEntity<ApiErrorResponse> response = handler.handleRateLimitExceeded(ex);
        assertEquals(HttpStatus.TOO_MANY_REQUESTS, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Too Many Requests", response.getBody().getError());
        assertEquals("Too many requests", response.getBody().getMessage());
        assertEquals("30", response.getHeaders().getFirst("Retry-After"));
    }

    @Test
    void testHandleGenericException() {
        Exception ex = new Exception("Something went wrong");
        ResponseEntity<ApiErrorResponse> response = handler.handleAllExceptions(ex, webRequest);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Internal Server Error", response.getBody().getError());
        assertEquals("Something went wrong", response.getBody().getMessage());
    }

    @Test
    void testHandleAllExceptions() {
        Exception ex = new Exception("Unexpected error");
        ResponseEntity<ApiErrorResponse> response = handler.handleAllExceptions(ex, webRequest);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Internal Server Error", response.getBody().getError());
        assertEquals("Unexpected error", response.getBody().getMessage());
    }
}
