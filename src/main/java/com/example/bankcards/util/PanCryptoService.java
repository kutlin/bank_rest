package com.example.bankcards.util;

import com.example.bankcards.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

@Service
public class PanCryptoService {

    private static final int GCM_TAG_LENGTH = 128;
    private static final int IV_SIZE = 12;
    private final SecretKeySpec secretKeySpec;

    public PanCryptoService(@Value("${app.pan.encryption-key}") String encryptionKey) {
        // Очищаем ключ от пробелов и лишних символов
        String cleanedKey = encryptionKey != null ? encryptionKey.trim() : "";
        
        byte[] keyBytes = cleanedKey.getBytes(StandardCharsets.UTF_8);
        
        // Поддержка ключей разной длины
        if (keyBytes.length == 16 || keyBytes.length == 24 || keyBytes.length == 32) {
            // AES поддерживает 128, 192, 256 бит
            this.secretKeySpec = new SecretKeySpec(keyBytes, "AES");
        } else {
            // Если длина не подходит — хешируем в SHA-256 для получения 32 байт
            try {
                MessageDigest digest = MessageDigest.getInstance("SHA-256");
                keyBytes = digest.digest(cleanedKey.getBytes(StandardCharsets.UTF_8));
                this.secretKeySpec = new SecretKeySpec(keyBytes, "AES");
                System.err.println("WARNING: Encryption key was " + encryptionKey.length() + " chars, hashed to 32 bytes");
            } catch (Exception e) {
                throw new IllegalArgumentException("Failed to process encryption key", e);
            }
        }
    }

    public String encrypt(String pan) {
        validatePan(pan);
        try {
            byte[] iv = new byte[IV_SIZE];
            new SecureRandom().nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, new GCMParameterSpec(GCM_TAG_LENGTH, iv));
            byte[] encrypted = cipher.doFinal(pan.getBytes(StandardCharsets.UTF_8));
            byte[] result = new byte[iv.length + encrypted.length];
            System.arraycopy(iv, 0, result, 0, iv.length);
            System.arraycopy(encrypted, 0, result, iv.length, encrypted.length);
            return Base64.getEncoder().encodeToString(result);
        } catch (Exception e) {
            throw new IllegalStateException("Cannot encrypt card number", e);
        }
    }

    public static String maskFromLast4(String last4) {
        return "**** **** **** " + last4;
    }

    public static String last4(String pan) {
        validatePan(pan);
        return pan.substring(pan.length() - 4);
    }

    private static void validatePan(String pan) {
        if (pan == null || !pan.matches("\\d{16}")) {
            throw new BadRequestException("Card number must be exactly 16 digits");
        }
    }
}