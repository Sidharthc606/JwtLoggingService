package com.hdfclife.secureauthservice.controller;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.http.HttpStatus.*;

import com.hdfclife.secureauthservice.dto.LoginRequest;
import com.hdfclife.secureauthservice.dto.LoginResponse;
import com.hdfclife.secureauthservice.dto.LogoutRequest;
import com.hdfclife.secureauthservice.dto.RefreshRequest;
import com.hdfclife.secureauthservice.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import jakarta.servlet.http.HttpServletRequest;

public class AuthControllerTest {

    @InjectMocks
    private AuthController authController;

    @Mock
    private AuthService authService;

    @Mock
    private HttpServletRequest httpServletRequest;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testLogin() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUserId("user123");
        loginRequest.setPassword("password");

        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setAccessToken("access-token");
        loginResponse.setRefreshToken("refresh-token");

        when(httpServletRequest.getRemoteAddr()).thenReturn("127.0.0.1");
        when(authService.loginWithRateLimit(loginRequest, "127.0.0.1"))
                .thenReturn(loginResponse);

        ResponseEntity<LoginResponse> response = authController.login(loginRequest, httpServletRequest);

        assertEquals(OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("access-token", response.getBody().getAccessToken());
        assertEquals("refresh-token", response.getBody().getRefreshToken());

        verify(authService, times(1)).loginWithRateLimit(loginRequest, "127.0.0.1");
    }

    @Test
    public void testRefresh() {
        RefreshRequest refreshRequest = new RefreshRequest("old-refresh-token");

        LoginResponse newLoginResponse = new LoginResponse();
        newLoginResponse.setAccessToken("new-access-token");
        newLoginResponse.setRefreshToken("new-refresh-token");

        when(authService.refreshToken(refreshRequest)).thenReturn(newLoginResponse);

        ResponseEntity<LoginResponse> response = authController.refresh(refreshRequest);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("new-access-token", response.getBody().getAccessToken());
        assertEquals("new-refresh-token", response.getBody().getRefreshToken());

        verify(authService, times(1)).refreshToken(refreshRequest);
    }


    @Test
    public void testLogout() {
        LogoutRequest logoutRequest = new LogoutRequest("some-refresh-token");
        logoutRequest.setRefreshToken("some-refresh-token");

        // Mock the service method (void method)
        doNothing().when(authService).logout(logoutRequest);

        ResponseEntity<Void> response = authController.logout(logoutRequest);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());

        // Ensure logout was called with correct argument
        verify(authService, times(1)).logout(logoutRequest);
    }
}
