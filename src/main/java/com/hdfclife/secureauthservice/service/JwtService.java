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

import com.hdfclife.secureauthservice.exception.InvalidJwtTokenException;
import com.hdfclife.secureauthservice.exception.JwtTokenExpiredException;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.UnsupportedJwtException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.Date;

/**
 * Service for generating, validating, and extracting information from JWTs.
 *
 * @author Sidharth
 */
@Service
@Slf4j
public class JwtService {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expirationMs}")
    private Long jwtExpirationMs;

    @Value("${jwt.refreshExpirationMs}")
    private Long refreshExpirationMs;

    public String generateAccessToken(String userId) {
        log.debug("Generating access token for userId={}", userId);
        return Jwts.builder()
                .setSubject(userId)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
                .signWith(SignatureAlgorithm.HS512, jwtSecret)
                .compact();
    }

    public String generateRefreshToken(String userId) {
        log.debug("Generating refresh token for userId={}", userId);
        return Jwts.builder()
                .setSubject(userId)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + refreshExpirationMs))
                .signWith(SignatureAlgorithm.HS512, jwtSecret)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser().setSigningKey(jwtSecret).parseClaimsJws(token);
            return true;
        } catch (ExpiredJwtException e) {
            log.warn("JWT token expired: {}", token);
            throw new JwtTokenExpiredException("JWT token has expired");
        } catch (UnsupportedJwtException e) {
            log.error("Invalid JWT token: {}", token);
            throw new InvalidJwtTokenException("JWT token is unsupported");
        } catch (MalformedJwtException e) {
            log.error("Invalid JWT token: {}", token);
            throw new InvalidJwtTokenException("JWT token is malformed");
        } catch (IllegalArgumentException e) {
            log.error("Invalid JWT token: {}", token);
            throw new InvalidJwtTokenException("JWT token is null or empty");
        }
    }

    public String getUserIdFromToken(String token) {
       try {
           return Jwts.parser()
                   .setSigningKey(jwtSecret)
                   .parseClaimsJws(token)
                   .getBody()
                   .getSubject();
       } catch (ExpiredJwtException e) {
           log.warn("JWT token expired while extracting userId: {}", token);
           throw new JwtTokenExpiredException("JWT token has expired");
       } catch (JwtException e) {
           log.error("Invalid JWT token while extracting userId: {}", token);
           throw new InvalidJwtTokenException("Invalid JWT token");
       }
    }

}
