package com.hdfclife.secureauthservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.hdfclife.secureauthservice.dto.UserDetailsResponse;
import com.hdfclife.secureauthservice.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.security.Principal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

public class UserControllerTest {

    private MockMvc mockMvc;
    private UserService userService;
    private UserController userController;
    private ObjectMapper objectMapper;

    @BeforeEach
    public void setup() {
        userService = Mockito.mock(UserService.class);
        userController = new UserController(userService);

        // Configure ObjectMapper with JavaTimeModule and disable timestamps
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // Make MockMvc use the custom ObjectMapper
        mockMvc = MockMvcBuilders.standaloneSetup(userController)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @Test
    public void getUserDetails_ShouldReturnUserDetails() throws Exception {
        // Arrange
        Principal principal = () -> "user123";

        UserDetailsResponse userDetailsResponse = new UserDetailsResponse(
                "John",
                "Doe",
                "user@example.com",
                LocalDate.of(1990, 1, 1),
                "user123"
        );

        Mockito.when(userService.getUserDetails(anyString())).thenReturn(userDetailsResponse);

        // Act
        MockHttpServletResponse response = mockMvc.perform(get("/api/user/myDetails")
                        .principal(principal)
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn()
                .getResponse();

        // Assert
        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(response.getContentType()).isEqualTo(MediaType.APPLICATION_JSON_VALUE);

        String content = response.getContentAsString();
        assertThat(content).contains("John");
        assertThat(content).contains("Doe");
        assertThat(content).contains("user@example.com");
        assertThat(content).contains("1990-01-01"); // now passes
        assertThat(content).contains("user123");

        Mockito.verify(userService, Mockito.times(1)).getUserDetails("user123");
    }
}

