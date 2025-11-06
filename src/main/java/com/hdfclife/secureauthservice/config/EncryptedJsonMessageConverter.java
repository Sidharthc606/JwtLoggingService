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
import com.hdfclife.secureauthservice.dto.EncryptedRequest;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpOutputMessage;
import org.springframework.http.MediaType;
import org.springframework.http.converter.AbstractHttpMessageConverter;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Message converter that decrypts JSON payloads into a target DTO type.
 *
 * @param <T> target DTO type
 * @author Sidharth
 */
public class EncryptedJsonMessageConverter<T> extends AbstractHttpMessageConverter<T> {

    private final ObjectMapper objectMapper;
    private final CryptoController cryptoController;
    private final Class<T> targetType;

    public EncryptedJsonMessageConverter(ObjectMapper objectMapper,
                                         CryptoController cryptoController,
                                         Class<T> targetType) {
        super(MediaType.APPLICATION_JSON);
        this.objectMapper = objectMapper;
        this.cryptoController = cryptoController;
        this.targetType = targetType;
    }

    @Override
    protected boolean supports(Class<?> clazz) {
        // Only convert for our target type
        return targetType.isAssignableFrom(clazz);
    }

    /**
     * Reads, decrypts, and deserializes the request body into the target DTO.
     */
    @Override
    protected T readInternal(Class<? extends T> clazz,
                             HttpInputMessage inputMessage) throws IOException, HttpMessageNotReadableException {
        // Read raw JSON
        String body = StreamUtils.copyToString(inputMessage.getBody(), StandardCharsets.UTF_8);

        EncryptedRequest encrypted = objectMapper.readValue(body, EncryptedRequest.class);

        try {
            // 1. Decrypt
            String decryptedJson = cryptoController.decrypt(encrypted.getPayload());

            // 2. Deserialize into target DTO
            return objectMapper.readValue(decryptedJson, targetType);
        } catch (Exception e) {
            throw new HttpMessageNotReadableException("Failed to decrypt/deserialize request", e, inputMessage);
        }
    }

    /**
     * Outbound encryption not supported.
     */
    @Override
    protected void writeInternal(T t,HttpOutputMessage outputMessage) {
        throw new UnsupportedOperationException("Outbound encryption not handled here");
    }
}
