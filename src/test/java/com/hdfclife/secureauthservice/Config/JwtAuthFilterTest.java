package com.hdfclife.secureauthservice.Config;

import com.hdfclife.secureauthservice.config.JwtAuthFilter;
import com.hdfclife.secureauthservice.exception.InvalidJwtTokenException;
import com.hdfclife.secureauthservice.service.JwtService;
import com.hdfclife.secureauthservice.service.MemberDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtAuthFilterTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private MemberDetailsService memberDetailsService;

    @Mock
    private FilterChain filterChain;

    private JwtAuthFilter filter;

    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        filter = new JwtAuthFilter(jwtService, memberDetailsService);
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
    }

    @Test
    void givenValidToken_whenDoFilter_thenAuthenticationSet() throws Exception {
        String token = "tok";
        request.addHeader("Authorization", "Bearer " + token);

        when(jwtService.getUserIdFromToken(token)).thenReturn("user123");
        when(jwtService.validateToken(token)).thenReturn(true);

        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                "user123", "", List.of()
        );
        when(memberDetailsService.loadUserByUsername("user123")).thenReturn(userDetails);

        filter.doFilter(request, response, filterChain);

        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals("user123", SecurityContextHolder.getContext().getAuthentication().getName());

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void givenInvalidToken_whenDoFilter_thenUnauthorizedResponse() throws Exception {
        String token = "invTok";
        request.addHeader("Authorization", "Bearer " + token);

        when(jwtService.getUserIdFromToken(token)).thenThrow(new InvalidJwtTokenException("Invalid token"));

        filter.doFilter(request, response, filterChain);

        assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
        assertTrue(response.getContentAsString().contains("Invalid token"));
    }
}
