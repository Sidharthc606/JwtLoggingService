package com.hdfclife.secureauthservice.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.hdfclife.secureauthservice.dto.SignupRequest;
import com.hdfclife.secureauthservice.dto.SignupResponse;
import com.hdfclife.secureauthservice.entity.Member;
import com.hdfclife.secureauthservice.exception.UserIdAlreadyExistsException;
import com.hdfclife.secureauthservice.repository.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.*;

class SignupServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private SignupService signupService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testRegisterUser_Success() {
        SignupRequest request = new SignupRequest();
        request.setFirstName("John");
        request.setLastName("Doe");
        request.setUserId("john123");
        request.setEmail("john@example.com");
        request.setPassword("pass123");
        request.setDob(LocalDate.of(1990, 1, 1));

        // Mock repository to return empty list (no existing users)
        when(memberRepository.findAllExistingUserIds(anyList())).thenReturn(Collections.emptyList());
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPass");

        SignupResponse response = signupService.registerUser(request);

        // Verify repository save was called
        ArgumentCaptor<Member> memberCaptor = ArgumentCaptor.forClass(Member.class);
        verify(memberRepository).save(memberCaptor.capture());
        Member savedMember = memberCaptor.getValue();

        assertEquals("John", savedMember.getFirstName());
        assertEquals("Doe", savedMember.getLastName());
        assertEquals("john123", savedMember.getUserId());
        assertEquals("encodedPass", savedMember.getPassword());
        assertEquals(LocalDate.of(1990, 1, 1), savedMember.getDob());

        // Verify response
        assertNotNull(response);
        assertEquals(200, response.getStatus());
        assertEquals("Signup successful", response.getMessage());
        assertNull(response.getSuggestions());
    }

//    @Test
//    void testRegisterUser_UserIdAlreadyExists() {
//        SignupRequest request = new SignupRequest();
//        request.setFirstName("John");
//        request.setLastName("Doe");
//        request.setUserId("john123");
//        request.setEmail("john@example.com");
//        request.setPassword("pass123");
//        request.setDob(LocalDate.of(1990, 1, 1));
//
//        // Mock repository to return that the requested userId already exists
//        when(memberRepository.findAllExistingUserIds(anyList()))
//                .thenReturn(Collections.singletonList("john123"));
//
//        UserIdAlreadyExistsException exception = assertThrows(
//                UserIdAlreadyExistsException.class,
//                () -> signupService.registerUser(request)
//        );
//
//        assertEquals("john123", exception.getUserId());
//        assertNotNull(exception.getSuggestions());
//        assertTrue(exception.getSuggestions().size() >= 3); // Should provide at least 3 suggestions
//    }
}
