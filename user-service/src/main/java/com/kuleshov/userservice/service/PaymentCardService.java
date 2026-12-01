package com.kuleshov.userservice.service;

import com.kuleshov.userservice.dto.PaymentCardCreateRequest;
import com.kuleshov.userservice.dto.PaymentCardResponse;
import com.kuleshov.userservice.entity.PaymentCard;
import com.kuleshov.userservice.entity.User;
import com.kuleshov.userservice.exception.PaymentCardLimitExceededException;
import com.kuleshov.userservice.exception.PaymentCardNotFoundException;
import com.kuleshov.userservice.exception.UserNotFoundException;
import com.kuleshov.userservice.mapper.PaymentCardMapper;
import com.kuleshov.userservice.repository.PaymentCardRepository;
import com.kuleshov.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentCardService {

    private static final int MAX_CARDS_PER_USER = 5;

    private final PaymentCardRepository paymentCardRepository;
    private final UserRepository userRepository;
    private final PaymentCardMapper paymentCardMapper;

    @Transactional
    public PaymentCardResponse createCard(PaymentCardCreateRequest request) {
        log.info("Attempting to create payment card for user ID: {}", request.userId());

        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new UserNotFoundException("User with ID " + request.userId() + " not found"));

        long cardCount = paymentCardRepository.countByUserId(request.userId());
        if (cardCount >= MAX_CARDS_PER_USER) {
            log.warn("User with ID {} has reached the maximum card limit of {}", request.userId(), MAX_CARDS_PER_USER);
            throw new PaymentCardLimitExceededException(
                    "User cannot have more than " + MAX_CARDS_PER_USER + " payment cards"
            );
        }

        PaymentCard card = paymentCardMapper.toEntity(request);
        card.setUser(user);

        PaymentCard savedCard = paymentCardRepository.save(card);
        log.info("Payment card successfully created with ID: {}", savedCard.getId());

        return paymentCardMapper.toResponse(savedCard);
    }

    @Transactional(readOnly = true)
    public PaymentCardResponse getCardById(Long id) {
        log.info("Fetching payment card by ID: {}", id);

        PaymentCard card = paymentCardRepository.findById(id)
                .orElseThrow(() -> new PaymentCardNotFoundException("Payment card with ID " + id + " not found"));

        return paymentCardMapper.toResponse(card);
    }

    @Transactional(readOnly = true)
    public List<PaymentCardResponse> getCardsByUserId(Long userId) {
        log.info("Fetching all payment cards for user ID: {}", userId);

        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException("User with ID " + userId + " not found");
        }

        return paymentCardRepository.findByUserId(userId).stream()
                .map(paymentCardMapper::toResponse)
                .toList();
    }

    @Transactional
    public PaymentCardResponse updateCard(Long id, PaymentCardCreateRequest request) {
        log.info("Attempting to update payment card with ID: {}", id);

        PaymentCard card = paymentCardRepository.findById(id)
                .orElseThrow(() -> new PaymentCardNotFoundException("Payment card with ID " + id + " not found"));

        paymentCardMapper.updateEntityFromRequest(request, card);
        PaymentCard updatedCard = paymentCardRepository.save(card);
        log.info("Payment card with ID {} successfully updated", id);

        return paymentCardMapper.toResponse(updatedCard);
    }

    @Transactional
    public void deleteCard(Long id) {
        log.info("Attempting to delete payment card with ID: {}", id);

        PaymentCard card = paymentCardRepository.findById(id)
                .orElseThrow(() -> new PaymentCardNotFoundException("Payment card with ID " + id + " not found"));

        paymentCardRepository.delete(card);
        log.info("Payment card with ID {} successfully deleted", id);
    }

    @Transactional
    public PaymentCardResponse activateCard(Long id) {
        log.info("Attempting to activate payment card with ID: {}", id);

        PaymentCard card = paymentCardRepository.findById(id)
                .orElseThrow(() -> new PaymentCardNotFoundException("Payment card with ID " + id + " not found"));

        card.setActive(true);
        PaymentCard activatedCard = paymentCardRepository.save(card);
        log.info("Payment card with ID {} successfully activated", id);

        return paymentCardMapper.toResponse(activatedCard);
    }

    @Transactional
    public PaymentCardResponse deactivateCard(Long id) {
        log.info("Attempting to deactivate payment card with ID: {}", id);

        PaymentCard card = paymentCardRepository.findById(id)
                .orElseThrow(() -> new PaymentCardNotFoundException("Payment card with ID " + id + " not found"));

        card.setActive(false);
        PaymentCard deactivatedCard = paymentCardRepository.save(card);
        log.info("Payment card with ID {} successfully deactivated", id);

        return paymentCardMapper.toResponse(deactivatedCard);
    }
}