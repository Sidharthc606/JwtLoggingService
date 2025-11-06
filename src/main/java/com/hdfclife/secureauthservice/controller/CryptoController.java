/*
 *  ***************************************************************************
 *  Copyright 2025 HDFCLIFE, Inc. All rights reserved.
 *  ***************************************************************************
 *  Sidharth Chaudhary (sidharth.chaudhary@hdfclife.com) Sep 9, 2025
 *  ***************************************************************************
 *
 *
 */

package com.hdfclife.secureauthservice.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;

/**
 * REST controller for RSA key management and decryption.
 *
 * @author Sidharth
 */
@RestController
@RequestMapping("/api/crypto")
public class CryptoController {

    private final KeyPair keyPair;

    /**
     * Generates an RSA key pair on startup.
     */
    public CryptoController() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        this.keyPair = generator.generateKeyPair();
    }

    /**
     * Returns the public key as a Base64 string.
     */
    @GetMapping("/publicKey")
    public String getPublicKey() {
        return Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded());
    }

    /**
     * Decrypts an RSA-encrypted payload.
     *
     * @param encrypted Base64 encoded encrypted string
     * @return decrypted plain text
     */
    public String decrypt(String encrypted) throws Exception {
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.DECRYPT_MODE, keyPair.getPrivate());
        byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(encrypted));
        return new String(decryptedBytes, StandardCharsets.UTF_8);
    }
}
