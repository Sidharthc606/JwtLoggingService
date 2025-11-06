/*
 *  ***************************************************************************
 *  Copyright 2025 HDFCLIFE, Inc. All rights reserved.
 *  ***************************************************************************
 *  Sidharth Chaudhary (sidharth.chaudhary@hdfclife.com) Sep 2, 2025
 *  ***************************************************************************
 *
 *
 */

package com.hdfclife.secureauthservice.controller;

import com.hdfclife.secureauthservice.dto.SignupRequest;
import com.hdfclife.secureauthservice.dto.SignupResponse;
import com.hdfclife.secureauthservice.service.SignupService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.MDC;

/**
 * REST controller for handling user signup requests.
 *
 * @author Sidharth
 */
@RestController
@RequestMapping("/api/signup")
@RequiredArgsConstructor
@CrossOrigin
@Slf4j
public class SignupController {

    private final SignupService signupService;

    /**
     * Registers a new user with the given signup request.
     *
     * @param request the signup request containing user details
     * @return ResponseEntity containing SignupResponse and HTTP status 200
     */
    @PostMapping
    public ResponseEntity<SignupResponse> signup(@Valid @RequestBody SignupRequest request) {
        MDC.put("eventType", "SIGNUP");
        MDC.put("username", request.getEmail());
        log.info("Received signup request for email: {}", request.getEmail());
        MDC.clear();
        SignupResponse response = signupService.registerUser(request);
        log.info("Signup successful for userId: {}", request.getUserId());
        return ResponseEntity.ok(response);
    }
}
