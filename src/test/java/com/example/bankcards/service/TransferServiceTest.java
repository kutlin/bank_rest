package com.example.bankcards.service;

import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;

class TransferServiceTest {

    private final TransferService transferService = new TransferService(null, null, null);

    @Test
    void shouldThrowWhenSourceAndTargetCardsAreEqual() {
        assertThrows(BadRequestException.class, () ->
                transferService.transferBetweenOwnCards("user", new TransferRequest(1L, 1L, BigDecimal.valueOf(100)))
        );
    }
}
