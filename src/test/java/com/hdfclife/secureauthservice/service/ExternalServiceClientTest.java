package com.hdfclife.secureauthservice.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ExternalServiceClientTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private ExternalServiceClient externalServiceClient;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testCallExternalService_Success() {
        // Arrange
        String mockResponse = "Mock Data";
        when(restTemplate.getForObject(anyString(), eq(String.class)))
                .thenReturn(mockResponse);

        // Act
        ResponseEntity<String> response = externalServiceClient.callExternalService();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockResponse, response.getBody());
        verify(restTemplate, times(1)).getForObject(anyString(), eq(String.class));
    }

    @Test
    public void testFallbackResponse_WhenExceptionOccurs() {
        // Act
        ResponseEntity<String> fallback = externalServiceClient.fallbackResponse(new RestClientException("Service down"));

        // Assert
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, fallback.getStatusCode());
        assertEquals("Service Unavailable", fallback.getBody());
    }
}

