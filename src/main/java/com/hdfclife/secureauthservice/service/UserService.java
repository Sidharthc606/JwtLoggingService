package com.hdfclife.secureauthservice.service;

import com.hdfclife.secureauthservice.dto.UserDetailsResponse;
import com.hdfclife.secureauthservice.entity.Member;
import com.hdfclife.secureauthservice.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Service for retrieving user-related information.
 *
 * @author Sidharth
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final MemberRepository memberRepository;

    /**
     * Fetches the user details for a given userId.
     *
     * @param userId the unique identifier of the user
     * @return UserDetailsResponse containing user information
     * @throws RuntimeException if the user is not found
     */
    public UserDetailsResponse getUserDetails(String userId) {
        log.debug("Looking up user details for userId={}", userId);
        Member member = memberRepository.findByUserId(userId)
                .orElseThrow(() -> {
                    log.error("User not found: {}", userId);
                    return new RuntimeException("User not found");
                });

        log.debug("User found: {}", member.getUserId());
        return new UserDetailsResponse(
                member.getFirstName(),
                member.getLastName(),
                member.getEmail(),
                member.getDob(),
                member.getUserId()

        );
    }
}
