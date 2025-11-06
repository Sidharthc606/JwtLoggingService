package com.hdfclife.secureauthservice.service;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import com.hdfclife.secureauthservice.dto.LoginRequest;
import com.hdfclife.secureauthservice.dto.LoginResponse;
import com.hdfclife.secureauthservice.dto.LogoutRequest;
import com.hdfclife.secureauthservice.dto.RefreshRequest;
import com.hdfclife.secureauthservice.exception.InvalidRefreshTokenException;
import com.hdfclife.secureauthservice.entity.*;
import com.hdfclife.secureauthservice.repository.MemberRepository;
import com.hdfclife.secureauthservice.service.AuthService;
import com.hdfclife.secureauthservice.service.JwtService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.Optional;

class AuthServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testLoginSuccess() {
        LoginRequest request = new LoginRequest("user1", "password");
        Member member = new Member();
        member.setUserId("user1");

        // Mock authentication
        Authentication auth = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(auth);

        // Mock repository
        when(memberRepository.findByUserId("user1")).thenReturn(Optional.of(member));

        // Mock JWT service
        when(jwtService.generateAccessToken("user1")).thenReturn("access-token");
        when(jwtService.generateRefreshToken("user1")).thenReturn("refresh-token");

        LoginResponse response = authService.login(request);

        assertEquals("access-token", response.getAccessToken());
        assertEquals("refresh-token", response.getRefreshToken());
        assertEquals("Bearer", response.getTokenType());
    }

    @Test
    void testLoginUserNotFound() {
        LoginRequest request = new LoginRequest("user1", "password");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(mock(Authentication.class));

        when(memberRepository.findByUserId("user1")).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> authService.login(request));
        assertEquals("User not found", ex.getMessage());
    }

//    @Test
//    void testRefreshTokenSuccess() {
//        String oldRefreshToken = "old-refresh";
//        String newAccessToken = "new-access";
//        String newRefreshToken = "new-refresh";
//
//        // Add old refresh token to valid set
//        authService.login(new LoginRequest("user1", "Welcome$9")); // we can bypass this by adding manually
//        authService.validRefreshTokens.add(oldRefreshToken);
//
//        when(jwtService.validateToken(oldRefreshToken)).thenReturn(true);
//        when(jwtService.getUserIdFromToken(oldRefreshToken)).thenReturn("user1");
//        when(jwtService.generateAccessToken("user1")).thenReturn(newAccessToken);
//        when(jwtService.generateRefreshToken("user1")).thenReturn(newRefreshToken);
//
//        RefreshRequest request = new RefreshRequest(oldRefreshToken);
//        LoginResponse response = authService.refreshToken(request);
//
//        assertEquals(newAccessToken, response.getAccessToken());
//        assertEquals(newRefreshToken, response.getRefreshToken());
//        assertTrue(authService.validRefreshTokens.contains(newRefreshToken));
//        assertFalse(authService.validRefreshTokens.contains(oldRefreshToken));
//    }

    @Test
    void testRefreshTokenSuccess() {
        String oldRefreshToken = "old-refresh";
        String newAccessToken = "new-access";
        String newRefreshToken = "new-refresh";

        // Directly add the old refresh token to valid set
        authService.validRefreshTokens.add(oldRefreshToken);

        // Mock JWT service
        when(jwtService.validateToken(oldRefreshToken)).thenReturn(true);
        when(jwtService.getUserIdFromToken(oldRefreshToken)).thenReturn("user1");
        when(jwtService.generateAccessToken("user1")).thenReturn(newAccessToken);
        when(jwtService.generateRefreshToken("user1")).thenReturn(newRefreshToken);

        RefreshRequest request = new RefreshRequest(oldRefreshToken);
        LoginResponse response = authService.refreshToken(request);

        assertEquals(newAccessToken, response.getAccessToken());
        assertEquals(newRefreshToken, response.getRefreshToken());
        assertTrue(authService.validRefreshTokens.contains(newRefreshToken));
        assertFalse(authService.validRefreshTokens.contains(oldRefreshToken));
    }


    @Test
    void testRefreshTokenInvalid() {
        RefreshRequest request = new RefreshRequest("invalid-token");

        InvalidRefreshTokenException ex = assertThrows(InvalidRefreshTokenException.class,
                () -> authService.refreshToken(request));

        assertEquals("Invalid refresh token", ex.getMessage());
    }

    @Test
    void testLogout() {
        String token = "some-refresh";
        authService.validRefreshTokens.add(token);

        authService.logout(new LogoutRequest(token));

        assertFalse(authService.validRefreshTokens.contains(token));
    }
}
