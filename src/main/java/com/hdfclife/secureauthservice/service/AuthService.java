/*
 *  ***************************************************************************
 *  Copyright 2025 HDFCLIFE, Inc. All rights reserved.
 *  ***************************************************************************
 *  Sidharth Chaudhary (sidharth.chaudhary@hdfclife.com) Sep 2, 2025
 *  ***************************************************************************
 *
 *
 */

package com.hdfclife.secureauthservice.service;

import com.hdfclife.secureauthservice.dto.LoginRequest;
import com.hdfclife.secureauthservice.dto.LoginResponse;
import com.hdfclife.secureauthservice.dto.LogoutRequest;
import com.hdfclife.secureauthservice.dto.RefreshRequest;
import com.hdfclife.secureauthservice.entity.Member;
import com.hdfclife.secureauthservice.exception.InvalidRefreshTokenException;
import com.hdfclife.secureauthservice.exception.RateLimitExceededException;
import com.hdfclife.secureauthservice.repository.MemberRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.swagger.v3.oas.models.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.slf4j.MDC;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;


/**
 * Service class handling authentication logic, login with rate limiting,
 * token refresh, and logout.
 *
 * @author Sidharth
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final MemberRepository memberRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final RateLimiterService rateLimiter;

    public final Set<String> validRefreshTokens = ConcurrentHashMap.newKeySet();

    /**
     * Logs in a user with rate limiting based on IP and userId.
     *
     * @param request   the login request
     * @param ipAddress the IP address of the client
     * @return LoginResponse containing access and refresh tokens
     */
    public LoginResponse loginWithRateLimit(LoginRequest request, String ipAddress) {
        String key = ipAddress + ":" + request.getUserId();
        MDC.put("eventType", "LOGIN_ATTEMPT");
        MDC.put("username", request.getUserId());
        log.info("Processing login with rate limit for key={}", key);
        MDC.clear();


        rateLimiter.recordAttempt(key);

        if (rateLimiter.isBlocked(key)) {
            long retryAfter = rateLimiter.getRemainingBlockTime(key);
            MDC.put("eventType", "RATE_LIMIT");
            MDC.put("username", request.getUserId());
            log.warn("Login blocked for key={} - retry after {} seconds", key, retryAfter);
            MDC.clear();
            throw new RateLimitExceededException(
                    "Too many login attempts. Try again after " + retryAfter + " seconds.",
                    retryAfter
            );
        }

        try {
            LoginResponse response = login(request);
            // No reset on success, so attempts are tracked for both success and failure
            MDC.put("eventType", "LOGIN_SUCCESS");
            MDC.put("username", request.getUserId());
            log.info("Login successful for userId={}", request.getUserId());
            MDC.clear();
            return response;
        } catch (BadCredentialsException ex) {
            // Only log failed attempt, do not record for rate limiting
            MDC.put("eventType", "LOGIN_ERROR");
            MDC.put("username", request.getUserId());
            log.warn("Failed login attempt for key={}", key);
            MDC.clear();

            if (rateLimiter.isBlocked(key)) {
                long retryAfter = rateLimiter.getRemainingBlockTime(key);
                MDC.put("eventType", "RATE_LIMIT");
                MDC.put("username", request.getUserId());
                log.error("Rate limit exceeded for key={} - blocked for {} seconds", key, retryAfter);
                MDC.clear();
                throw new RateLimitExceededException(
                        "Too many login attempts. Try again after " + retryAfter + " seconds.",
                        retryAfter
                );
            }
            throw ex;
        }
    }

    /**
     * Performs standard login authentication.
     *
     * @param request the login request
     * @return LoginResponse containing access and refresh tokens
     */


    public LoginResponse login(LoginRequest request)   {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUserId(),
                        request.getPassword()
                )
        );

        Member member = memberRepository.findByUserId(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));


        String accessToken = jwtService.generateAccessToken(member.getUserId());
        String refreshToken = jwtService.generateRefreshToken(member.getUserId());

        validRefreshTokens.add(refreshToken);
        MDC.put("eventType", "TOKEN_GENERATED");
        MDC.put("username", member.getUserId());
        log.info("Generated access and refresh tokens for userId={}", member.getUserId());
        MDC.clear();

        return new LoginResponse(accessToken, refreshToken, "Bearer");
    }


    /**
     * Refreshes tokens using a valid refresh token.
     *
     * @param request the refresh request
     * @return LoginResponse containing new access and refresh tokens
     */
    public LoginResponse refreshToken(RefreshRequest request) {
        String refreshToken = request.getRefreshToken();
        MDC.put("eventType", "REFRESH_ATTEMPT");
        MDC.put("username", "N/A");
        log.info("Refreshing token for userId={}", jwtService.getUserIdFromToken(refreshToken));
        MDC.clear();

        if (!validRefreshTokens.contains(refreshToken) || !jwtService.validateToken(refreshToken)) {
            MDC.put("eventType", "REFRESH_ERROR");
            MDC.put("username", "N/A");
            log.error("Invalid refresh token attempted for userId={}", jwtService.getUserIdFromToken(refreshToken));
            MDC.clear();
            throw new InvalidRefreshTokenException("Invalid refresh token");
        }

        String userId = jwtService.getUserIdFromToken(refreshToken);
        String newAccessToken = jwtService.generateAccessToken(userId);
        String newRefreshToken = jwtService.generateRefreshToken(userId);

        validRefreshTokens.remove(refreshToken);
        validRefreshTokens.add(newRefreshToken);

        MDC.put("eventType", "REFRESH_SUCCESS");
        MDC.put("username", userId);
        log.info("Refresh token successful for userId={}", userId);
        MDC.clear();
        return new LoginResponse(newAccessToken, newRefreshToken, "Bearer");
    }

    /**
     * Logs out a user by invalidating the refresh token.
     *
     * @param request the logout request
     */
    public void logout(LogoutRequest request) {
        String userId = "N/A";
        try {
            userId = jwtService.getUserIdFromToken(request.getRefreshToken());
        } catch (Exception e) {
            // If token is invalid, keep userId as N/A
        }
        MDC.put("eventType", "LOGOUT_ATTEMPT");
        MDC.put("username", userId);
        log.info("Logout attempt for userId={}", userId);
        MDC.clear();
        validRefreshTokens.remove(request.getRefreshToken());
        MDC.put("eventType", "LOGOUT_SUCCESS");
        MDC.put("username", userId);
        log.info("Logout successful for userId={}", userId);
        MDC.clear();
    }
}
