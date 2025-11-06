package com.hdfclife.secureauthservice.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.hdfclife.secureauthservice.service.ExternalServiceClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ApiControllerTest {

    private ExternalServiceClient externalServiceClient;
    private ApiController apiController;

    @BeforeEach
    void setUp() {
        // Create mock manually, no Spring context
        externalServiceClient = mock(ExternalServiceClient.class);
        apiController = new ApiController(externalServiceClient);
    }

    @Test
    void getData_ShouldReturnServiceResponse() {
        // Arrange
        ResponseEntity<String> mockResponse = ResponseEntity.ok("Service Data");
        when(externalServiceClient.callExternalService()).thenReturn(mockResponse);

        // Act
        ResponseEntity<String> response = apiController.getData();

        // Assert
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Service Data", response.getBody());

        // Verify method call
        verify(externalServiceClient, times(1)).callExternalService();
    }
}

