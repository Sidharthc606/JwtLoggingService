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

import com.hdfclife.secureauthservice.dto.SignupRequest;
import com.hdfclife.secureauthservice.dto.SignupResponse;
import com.hdfclife.secureauthservice.entity.Member;
import com.hdfclife.secureauthservice.exception.UserIdAlreadyExistsException;
import com.hdfclife.secureauthservice.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.slf4j.MDC;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;


@Service
@RequiredArgsConstructor
@Slf4j
public class SignupService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final Random random = new Random();

    public SignupResponse registerUser(SignupRequest request) {
        MDC.put("eventType", "SIGNUP_ATTEMPT");
        MDC.put("username", request.getEmail());
        log.info("Signup attempt for email: {} and userId: {}", request.getEmail(), request.getUserId());
        MDC.clear();

        log.debug("Generating initial userId suggestions for firstName: {}", request.getFirstName());
        Set<String> suggestions = new LinkedHashSet<>();
        while (suggestions.size() < 3) {
            suggestions.add(request.getFirstName() + (100 + random.nextInt(900)));
        }

        List<String> candidates = new ArrayList<>(suggestions);
        candidates.add(request.getUserId());
        log.debug("Checking existing userIds and emails in DB: {}", candidates);

        List<Member> existingMembers = memberRepository.findByUserIdInOrEmail(candidates, request.getEmail());

        boolean emailExists = existingMembers.stream()
                .anyMatch(m -> m.getEmail().equals(request.getEmail()));

        boolean userIdExists = existingMembers.stream()
                .anyMatch(m -> m.getUserId().equals(request.getUserId()));

        if (emailExists) {
            MDC.put("eventType", "SIGNUP_ERROR");
            MDC.put("username", request.getEmail());
            log.warn("Signup failed: email {} already exists", request.getEmail());
            MDC.clear();
            throw new UserIdAlreadyExistsException("email", request.getEmail(), null);
        }

        if (userIdExists) {
            MDC.put("eventType", "SIGNUP_ERROR");
            MDC.put("username", request.getUserId());
            log.warn("Signup failed: userId {} already exists", request.getUserId());
            MDC.clear();
            suggestions.removeAll(existingMembers.stream()
                    .map(Member::getUserId)
                    .toList());

            while (suggestions.size() < 3) {
                String candidate = request.getFirstName() + (100 + random.nextInt(900));
                if (existingMembers.stream().noneMatch(m -> m.getUserId().equals(candidate))) {
                    suggestions.add(candidate);
                }
            }

            log.debug("Generated alternative userId suggestions: {}", suggestions);
            throw new UserIdAlreadyExistsException("userId", request.getUserId(), new ArrayList<>(suggestions));
        }
        Member user = new Member();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setUserId(request.getUserId());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setDob(request.getDob());

        memberRepository.save(user);

        MDC.put("eventType", "SIGNUP_SUCCESS");
        MDC.put("username", user.getUserId());
        log.info("User saved successfully: userId = {}, email = {}", user.getUserId(), user.getEmail());
        MDC.clear();

        return new SignupResponse("Signup successful", 200, null);
    }
}
