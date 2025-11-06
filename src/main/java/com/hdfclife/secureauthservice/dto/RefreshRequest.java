package com.hdfclife.secureauthservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * DTO for refresh token request.
 * @author Shriraj
 */

@Data
@AllArgsConstructor
public class RefreshRequest {

    @NotBlank(message = "Refresh token cannot be blank")
    private String refreshToken;
}
