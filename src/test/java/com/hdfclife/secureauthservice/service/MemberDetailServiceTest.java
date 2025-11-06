package com.hdfclife.secureauthservice.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.hdfclife.secureauthservice.entity.Member;
import com.hdfclife.secureauthservice.repository.MemberRepository;
import com.hdfclife.secureauthservice.service.MemberDetailsService;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

class MemberDetailsServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private MemberDetailsService memberDetailsService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testLoadUserByUsernameSuccess() {
        // Arrange
        String userId = "user123";
        Member member = new Member();
        member.setUserId(userId);
        member.setPassword("pass123");

        when(memberRepository.findByUserId(userId)).thenReturn(Optional.of(member));

        // Act
        UserDetails userDetails = memberDetailsService.loadUserByUsername(userId);

        // Assert
        assertNotNull(userDetails);
        assertEquals(userId, userDetails.getUsername());
        assertEquals("pass123", userDetails.getPassword());
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("USER")));
    }

//    @Test
//    void testLoadUserByUsernameNotFound() {
//        // Arrange
//        String userId = "unknownUser";
//        when(memberRepository.findByUserId(userId)).thenReturn(Optional.empty());
//
//        // Act & Assert
//        UsernameNotFoundException exception = assertThrows(
//                UsernameNotFoundException.class,
//                () -> memberDetailsService.loadUserByUsername(userId)
//        );
//
//        assertEquals("User not found", exception.getMessage());
//    }
}
