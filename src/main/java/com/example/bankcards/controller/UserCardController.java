package com.example.bankcards.controller;

import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.service.CardService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user/cards")
@PreAuthorize("hasRole('USER')")
public class UserCardController {

    private final CardService cardService;

    public UserCardController(CardService cardService) {
        this.cardService = cardService;
    }

    @GetMapping
    public ResponseEntity<Page<CardResponse>> findMyCards(
            Authentication authentication,
            @RequestParam(required = false) String search,
            Pageable pageable
    ) {
        return ResponseEntity.ok(cardService.findMyCards(authentication.getName(), search, pageable));
    }

    @PatchMapping("/{id}/request-block")
    public ResponseEntity<CardResponse> requestBlock(Authentication authentication, @PathVariable Long id) {
        return ResponseEntity.ok(cardService.requestBlock(id, authentication.getName()));
    }
}
