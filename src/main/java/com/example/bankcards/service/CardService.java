package com.example.bankcards.service;

import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.dto.CreateCardRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.ForbiddenException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.PanCryptoService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final PanCryptoService panCryptoService;

    public CardService(CardRepository cardRepository, UserRepository userRepository, PanCryptoService panCryptoService) {
        this.cardRepository = cardRepository;
        this.userRepository = userRepository;
        this.panCryptoService = panCryptoService;
    }

    public CardResponse create(CreateCardRequest request) {
        User user = userRepository.findById(request.userId()).orElseThrow(() -> new NotFoundException("User not found"));
        Card card = new Card();
        card.setUser(user);
        card.setEncryptedPan(panCryptoService.encrypt(request.cardNumber()));
        card.setPanLast4(PanCryptoService.last4(request.cardNumber()));
        card.setOwnerName(request.ownerName());
        card.setExpirationDate(request.expirationDate());
        card.setStatus(CardStatus.ACTIVE);
        card.setBalance(request.balance());
        return toResponse(cardRepository.save(card));
    }

    public Page<CardResponse> findAll(Pageable pageable) {
        return cardRepository.findAll(pageable).map(this::toResponseWithExpiryCheck);
    }

    public Page<CardResponse> findMyCards(String username, String search, Pageable pageable) {
        User user = userRepository.findByUsername(username).orElseThrow(() -> new NotFoundException("User not found"));
        Page<Card> cards = (search == null || search.isBlank())
                ? cardRepository.findByUser(user, pageable)
                : cardRepository.findByUserAndOwnerNameContainingIgnoreCase(user, search, pageable);
        return cards.map(this::toResponseWithExpiryCheck);
    }

    public CardResponse blockByAdmin(Long cardId) { return updateStatus(cardId, CardStatus.BLOCKED); }
    public CardResponse activateByAdmin(Long cardId) { return updateStatus(cardId, CardStatus.ACTIVE); }

    public CardResponse requestBlock(Long cardId, String username) {
        Card card = getCard(cardId);
        if (!card.getUser().getUsername().equals(username)) {
            throw new ForbiddenException("Card does not belong to current user");
        }
        card.setStatus(CardStatus.BLOCK_REQUESTED);
        return toResponse(cardRepository.save(card));
    }

    public void delete(Long cardId) {
        cardRepository.delete(getCard(cardId));
    }

    public Card getOwnCard(String username, Long cardId) {
        Card card = getCard(cardId);
        if (!card.getUser().getUsername().equals(username)) {
            throw new ForbiddenException("Card does not belong to current user");
        }
        applyExpiredStatus(card);
        return card;
    }

    public Card getCard(Long cardId) {
        return cardRepository.findById(cardId).orElseThrow(() -> new NotFoundException("Card not found"));
    }

    private CardResponse updateStatus(Long cardId, CardStatus status) {
        Card card = getCard(cardId);
        card.setStatus(status);
        return toResponse(cardRepository.save(card));
    }

    private CardResponse toResponseWithExpiryCheck(Card card) {
        applyExpiredStatus(card);
        return toResponse(cardRepository.save(card));
    }

    private void applyExpiredStatus(Card card) {
        if (card.getExpirationDate().isBefore(LocalDate.now())) {
            card.setStatus(CardStatus.EXPIRED);
        }
    }

    public CardResponse toResponse(Card card) {
        return new CardResponse(
                card.getId(),
                PanCryptoService.maskFromLast4(card.getPanLast4()),
                card.getOwnerName(),
                card.getExpirationDate(),
                card.getStatus(),
                card.getBalance()
        );
    }
}
