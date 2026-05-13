package com.example.bankcards.service;

import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.dto.TransferResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Transfer;
import com.example.bankcards.entity.TransferStatus;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.exception.ForbiddenException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Service
public class TransferService {

    private final CardService cardService;
    private final CardRepository cardRepository;
    private final TransferRepository transferRepository;

    public TransferService(CardService cardService, CardRepository cardRepository, TransferRepository transferRepository) {
        this.cardService = cardService;
        this.cardRepository = cardRepository;
        this.transferRepository = transferRepository;
    }

    @Transactional
    public TransferResponse transferBetweenOwnCards(String username, TransferRequest request) {
        if (request.fromCardId().equals(request.toCardId())) {
            throw new BadRequestException("Transfer between identical cards is not allowed");
        }

        Card from = getOwnCard(username, request.fromCardId());
        Card to = getOwnCard(username, request.toCardId());

        validateCardStatus(from);
        validateCardStatus(to);

        if (from.getBalance().compareTo(request.amount()) < 0) {
            throw new BadRequestException("Insufficient funds");
        }

        from.setBalance(from.getBalance().subtract(request.amount()));
        to.setBalance(to.getBalance().add(request.amount()));
        cardRepository.save(from);
        cardRepository.save(to);

        Transfer transfer = new Transfer();
        transfer.setFromCard(from);
        transfer.setToCard(to);
        transfer.setAmount(request.amount());
        transfer.setStatus(TransferStatus.SUCCESS);
        transfer.setCreatedAt(OffsetDateTime.now());
        Transfer saved = transferRepository.save(transfer);

        return new TransferResponse(saved.getId(), from.getId(), to.getId(), request.amount(), saved.getCreatedAt());
    }

    public BigDecimal getOwnCardBalance(String username, Long cardId) {
        Card card = cardService.getCard(cardId);
        if (!card.getUser().getUsername().equals(username)) {
            throw new ForbiddenException("Card does not belong to current user");
        }
        return card.getBalance();
    }

    private Card getOwnCard(String username, Long cardId) {
        Card card = cardService.getCard(cardId);
        if (!card.getUser().getUsername().equals(username)) {
            throw new ForbiddenException("Card does not belong to current user");
        }
        return card;
    }

    private void validateCardStatus(Card card) {
        if (card.getStatus() != CardStatus.ACTIVE) {
            throw new BadRequestException("Card is not active");
        }
    }
}