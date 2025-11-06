package com.hdfclife.secureauthservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.hdfclife.secureauthservice.dto.SignupRequest;
import com.hdfclife.secureauthservice.dto.SignupResponse;
import com.hdfclife.secureauthservice.service.SignupService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

public class SignupControllerTest {

    private MockMvc mockMvc;
    private SignupService signupService;
    private SignupController signupController;
    private ObjectMapper objectMapper;

    @BeforeEach
    public void setup() {
        signupService = Mockito.mock(SignupService.class);
        signupController = new SignupController(signupService);
        mockMvc = MockMvcBuilders.standaloneSetup(signupController).build();

        // Enable LocalDate serialization
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    @Test
    public void signup_ShouldReturnUsernameSuggestions() throws Exception {
        // Arrange
        SignupRequest signupRequest = new SignupRequest();
        signupRequest.setFirstName("John");
        signupRequest.setLastName("Doe");
        signupRequest.setUserId("user123");
        signupRequest.setEmail("user@example.com");
        signupRequest.setPassword("StrongP@ssword1");
        signupRequest.setDob(LocalDate.of(1990, 1, 1));

        // Username suggestions
        SignupResponse signupResponse = new SignupResponse(
                "Signup successful",
                200,
                Arrays.asList("JohnDoe123", "JDoe90", "John_D"));

        Mockito.when(signupService.registerUser(any(SignupRequest.class))).thenReturn(signupResponse);

        // Act
        MockHttpServletResponse response = mockMvc.perform(post("/api/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signupRequest)))
                .andReturn()
                .getResponse();

        // Assert
        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(response.getContentType()).isEqualTo(MediaType.APPLICATION_JSON_VALUE);
        assertThat(response.getContentAsString()).contains("Signup successful");
        assertThat(response.getContentAsString()).contains("200");
        assertThat(response.getContentAsString()).contains("JohnDoe123");
        assertThat(response.getContentAsString()).contains("JDoe90");
        assertThat(response.getContentAsString()).contains("John_D");

        Mockito.verify(signupService, Mockito.times(1)).registerUser(any(SignupRequest.class));
    }
}
