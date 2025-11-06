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

import com.hdfclife.secureauthservice.dto.UserDetailsResponse;
import com.hdfclife.secureauthservice.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

/**
 * REST controller to handle user-related endpoints.
 *
 * @author Sidharth
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@CrossOrigin
@Slf4j
public class UserController {

    private final UserService userService;

    /**
     * Retrieves the details of the currently authenticated user.
     *
     * @param principal the security principal representing the logged-in user
     * @return ResponseEntity containing user details
     */
    @GetMapping("/myDetails")
    public ResponseEntity<UserDetailsResponse> getUserDetails(Principal principal) {
        String userId = principal.getName();
        log.info("Fetching details for user {}", userId);
        UserDetailsResponse response = userService.getUserDetails(userId);
        log.info("Successfully fetched details for user {}", userId);
        return ResponseEntity.ok(response);
    }
}
