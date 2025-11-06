package com.hdfclife.secureauthservice.service;
import com.hdfclife.secureauthservice.dto.UserDetailsResponse;
import com.hdfclife.secureauthservice.entity.Member;
import com.hdfclife.secureauthservice.repository.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    private MemberRepository memberRepository;
    private UserService userService;

    @BeforeEach
    void setUp() {
        memberRepository = mock(MemberRepository.class);
        userService = new UserService(memberRepository);
    }

    @Test
    void getUserDetails_ShouldReturnUserDetails_WhenUserExists() {
        // Arrange
        String userId = "user123";
        Member mockMember = new Member();
        mockMember.setUserId(userId);
        mockMember.setFirstName("John");
        mockMember.setLastName("Doe");
        mockMember.setEmail("user@example.com");
        mockMember.setDob(LocalDate.of(1990, 1, 1));

        when(memberRepository.findByUserId(userId)).thenReturn(Optional.of(mockMember));

        // Act
        UserDetailsResponse response = userService.getUserDetails(userId);

        // Assert
        assertNotNull(response);
        assertEquals("John", response.getFirstName());
        assertEquals("Doe", response.getLastName());
        assertEquals("user@example.com", response.getEmail());
        assertEquals(LocalDate.of(1990, 1, 1), response.getDob());
        assertEquals("user123", response.getUserId());
    }

    @Test
    void getUserDetails_ShouldThrowException_WhenUserNotFound() {
        // Arrange
        String userId = "nonexistent";
        when(memberRepository.findByUserId(userId)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                userService.getUserDetails(userId)
        );
        assertEquals("User not found", exception.getMessage());
    }
}

