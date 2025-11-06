/*
 *  ***************************************************************************
 *  Copyright 2025 HDFCLIFE, Inc. All rights reserved.
 *  ***************************************************************************
 *  Sidharth Chaudhary (sidharth.chaudhary@hdfclife.com) Sep 9, 2025
 *  ***************************************************************************
 *
 *
 */

package com.hdfclife.secureauthservice.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hdfclife.secureauthservice.controller.CryptoController;
import com.hdfclife.secureauthservice.dto.LoginRequest;
import com.hdfclife.secureauthservice.dto.SignupRequest;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * Configures custom message converters for encrypted requests.
 * Registers converters for {@link SignupRequest} and {@link LoginRequest}.
 *
 * @author Sidharth
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final ObjectMapper objectMapper;
    private final CryptoController cryptoController;

    public WebConfig(ObjectMapper objectMapper, CryptoController cryptoController) {
        this.objectMapper = objectMapper;
        this.cryptoController = cryptoController;
    }

    /**
     * Adds converters that decrypt incoming JSON before deserialization.
     */
    @Override
    public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
        converters.add(0, new EncryptedJsonMessageConverter<>(objectMapper, cryptoController, SignupRequest.class));
        converters.add(0, new EncryptedJsonMessageConverter<>(objectMapper, cryptoController, LoginRequest.class));
    }
}
