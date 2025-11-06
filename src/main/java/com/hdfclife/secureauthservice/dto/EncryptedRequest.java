/*
 *  ***************************************************************************
 *  Copyright 2025 HDFCLIFE, Inc. All rights reserved.
 *  ***************************************************************************
 *  Sidharth Chaudhary (sidharth.chaudhary@hdfclife.com) Sep 9, 2025
 *  ***************************************************************************
 *
 *
 */

package com.hdfclife.secureauthservice.dto;

import lombok.Data;

/**
 * DTO for encrypted request payloads.
 *
 * @author Sidharth
 */
@Data
public class EncryptedRequest {

    private String payload;
}
