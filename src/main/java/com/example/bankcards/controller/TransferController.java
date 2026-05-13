package com.example.bankcards.controller;

import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.dto.TransferResponse;
import com.example.bankcards.service.TransferService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/user/transfers")
@PreAuthorize("hasRole('USER')")
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping
    public ResponseEntity<TransferResponse> transfer(Authentication authentication, @Valid @RequestBody TransferRequest request) {
        return ResponseEntity.ok(transferService.transferBetweenOwnCards(authentication.getName(), request));
    }

    @GetMapping("/balance/{cardId}")
    public ResponseEntity<Map<String, BigDecimal>> balance(Authentication authentication, @PathVariable Long cardId) {
        BigDecimal balance = transferService.getOwnCardBalance(authentication.getName(), cardId);
        return ResponseEntity.ok(Map.of("balance", balance));
    }
}
