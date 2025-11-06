package com.hdfclife.secureauthservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * DTO for logout request.
 * @author Shriraj
 */
@Data
@AllArgsConstructor
public class LogoutRequest {

    private String refreshToken;
}
