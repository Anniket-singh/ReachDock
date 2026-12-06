
package com.ReachDock.backend.sender.service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

@Service
public class SmtpCredentialEncryptionService {

    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH = 128;

    private final String encodedKey;
    private SecretKeySpec secretKey;

    private final SecureRandom secureRandom = new SecureRandom();

    public SmtpCredentialEncryptionService(
            @Value("${app.security.smtp-encryption-key}")
            String encodedKey
    ) {
        this.encodedKey = encodedKey;
    }

    @PostConstruct
    public void initialize() {
        byte[] keyBytes;

        try {
            keyBytes = Base64.getDecoder().decode(encodedKey);
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException(
                    "SMTP encryption key must be valid Base64",
                    exception
            );
        }

        if (keyBytes.length != 32) {
            throw new IllegalStateException(
                    "SMTP encryption key must decode to exactly 32 bytes"
            );
        }

        this.secretKey = new SecretKeySpec(keyBytes, "AES");
    }

    public String encrypt(String plainText) {
        try {
            byte[] iv = new byte[IV_LENGTH];
            secureRandom.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(ALGORITHM);

            GCMParameterSpec parameterSpec =
                    new GCMParameterSpec(TAG_LENGTH, iv);

            cipher.init(Cipher.ENCRYPT_MODE, secretKey, parameterSpec);

            byte[] encryptedBytes = cipher.doFinal(
                    plainText.getBytes(java.nio.charset.StandardCharsets.UTF_8)
            );

            return "v1:"
                    + Base64.getEncoder().encodeToString(iv)
                    + ":"
                    + Base64.getEncoder().encodeToString(encryptedBytes);

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to encrypt SMTP credentials",
                    exception
            );
        }
    }

    public String decrypt(String encryptedText) {
        try {
            String[] parts = encryptedText.split(":", 3);

            if (parts.length != 3 || !"v1".equals(parts[0])) {
                throw new IllegalArgumentException(
                        "Unsupported encrypted credential format"
                );
            }

            byte[] iv = Base64.getDecoder().decode(parts[1]);
            byte[] encryptedBytes = Base64.getDecoder().decode(parts[2]);

            if (iv.length != IV_LENGTH) {
                throw new IllegalArgumentException("Invalid encryption IV");
            }

            Cipher cipher = Cipher.getInstance(ALGORITHM);

            GCMParameterSpec parameterSpec =
                    new GCMParameterSpec(TAG_LENGTH, iv);

            cipher.init(Cipher.DECRYPT_MODE, secretKey, parameterSpec);

            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);

            return new String(
                    decryptedBytes,
                    java.nio.charset.StandardCharsets.UTF_8
            );

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to decrypt SMTP credentials",
                    exception
            );
        }
    }
}
