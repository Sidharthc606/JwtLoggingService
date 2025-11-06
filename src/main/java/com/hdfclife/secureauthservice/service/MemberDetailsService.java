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

import com.hdfclife.secureauthservice.entity.Member;
import com.hdfclife.secureauthservice.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Service implementation of {@link UserDetailsService} to load user-specific data for authentication.
 * <p>
 * This service fetches {@link Member} details from the database and maps them to Spring Security {@link UserDetails}.
 * </p>
 *
 * @author Sidharth
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MemberDetailsService implements UserDetailsService {

    private final MemberRepository memberRepository;

    /**
     * Locates the user based on the provided {@code userId}.
     *
     * @param userId the user identifier (username)
     * @return a fully populated {@link UserDetails} object
     * @throws UsernameNotFoundException if the user cannot be found
     */
    @Override
    public UserDetails loadUserByUsername(String userId) throws UsernameNotFoundException {
        log.info("Attempting to load user details for userId: {}", userId);
        Member member = memberRepository.findByUserId(userId)
                .orElseThrow(() -> {
                    log.warn("User not found with userId: {}", userId);
                    return new UsernameNotFoundException("User not found with userId: " + userId);
                });

        log.info("User found: {}", member.getUserId());
        return User.builder()
                .username(member.getUserId())
                .password(member.getPassword())
                .authorities("USER")
                .build();
    }
}
