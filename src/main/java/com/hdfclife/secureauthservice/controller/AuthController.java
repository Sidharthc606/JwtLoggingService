/*
 *  ***************************************************************************
 *  Copyright 2025 HDFCLIFE, Inc. All rights reserved.
 *  ***************************************************************************
 *  Sidharth Chaudhary (sidharth.chaudhary@hdfclife.com) Sep 3, 2025
 *  ***************************************************************************
 *
 *
 */

package com.hdfclife.secureauthservice.controller;

import com.hdfclife.secureauthservice.dto.*;
import com.hdfclife.secureauthservice.service.AuthService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.MDC;

/**
 * REST controller for authentication operations like login, refresh, and logout.
 * Handles requests under "/api/auth".
 *
 * @author Sidharth
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin
@Slf4j
public class AuthController {

    private final AuthService authService;

    /**
     * Authenticates a user with userId and password, applying rate limiting by IP address.
     *
     * @param request     the login request containing userId and password
     * @param httpRequest the HttpServletRequest to retrieve client IP address
     * @return LoginResponse containing access and refresh tokens
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request,
                                    HttpServletRequest httpRequest) {
        String ip = httpRequest.getRemoteAddr();
        MDC.put("eventType", "LOGIN");
        MDC.put("username", request.getUserId());
        log.info("Login attempt for userId={} from IP={}", request.getUserId(), ip);
        MDC.clear();
        return ResponseEntity.ok(authService.loginWithRateLimit(request, ip));

    }

    /**
     * Refreshes access and refresh tokens using a valid refresh token.
     *
     * @param request the refresh request containing refresh token
     * @return LoginResponse with new tokens
     */
    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        MDC.put("eventType", "REFRESH");
        MDC.put("username", "N/A");
        log.info("Refreshing token for refreshToken={}", request.getRefreshToken());
        MDC.clear();
        return ResponseEntity.ok(authService.refreshToken(request));
    }

    /**
     * Logs out a user by invalidating the refresh token.
     *
     * @param request the logout request containing refresh token
     * @return empty 200 OK response
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestBody LogoutRequest request) {
        MDC.put("eventType", "LOGOUT");
        MDC.put("username", "N/A");
        log.info("Logging out refreshToken={}", request.getRefreshToken());
        MDC.clear();
        authService.logout(request);
        return ResponseEntity.ok().build();
    }
}
