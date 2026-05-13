package com.example.bankcards.service;

import com.example.bankcards.util.PanCryptoService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class PanCryptoServiceTest {

    @Test
    void shouldEncryptAndMask() {
        PanCryptoService service = new PanCryptoService("12345678901234567890123456789012");
        String encrypted = service.encrypt("1234567812345678");
        assertNotNull(encrypted);
        assertEquals("**** **** **** 5678", PanCryptoService.maskFromLast4(PanCryptoService.last4("1234567812345678")));
    }
}
