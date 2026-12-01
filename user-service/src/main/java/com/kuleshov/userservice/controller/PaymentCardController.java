package com.kuleshov.userservice.controller;

import com.kuleshov.userservice.dto.PaymentCardCreateRequest;
import com.kuleshov.userservice.dto.PaymentCardResponse;
import com.kuleshov.userservice.service.PaymentCardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cards")
@RequiredArgsConstructor
@Slf4j
public class PaymentCardController {

    private final PaymentCardService paymentCardService;

    @PostMapping
    public ResponseEntity<PaymentCardResponse> createCard(@Valid @RequestBody PaymentCardCreateRequest request) {
        log.info("Received request to create payment card for user ID: {}", request.userId());
        PaymentCardResponse response = paymentCardService.createCard(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentCardResponse> getCardById(@PathVariable Long id) {
        log.info("Received request to get payment card by ID: {}", id);
        PaymentCardResponse response = paymentCardService.getCardById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PaymentCardResponse>> getCardsByUserId(@PathVariable Long userId) {
        log.info("Received request to get all payment cards for user ID: {}", userId);
        List<PaymentCardResponse> cards = paymentCardService.getCardsByUserId(userId);
        return ResponseEntity.ok(cards);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PaymentCardResponse> updateCard(
            @PathVariable Long id,
            @Valid @RequestBody PaymentCardCreateRequest request
    ) {
        log.info("Received request to update payment card with ID: {}", id);
        PaymentCardResponse response = paymentCardService.updateCard(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCard(@PathVariable Long id) {
        log.info("Received request to delete payment card with ID: {}", id);
        paymentCardService.deleteCard(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/activate")
    public ResponseEntity<PaymentCardResponse> activateCard(@PathVariable Long id) {
        log.info("Received request to activate payment card with ID: {}", id);
        PaymentCardResponse response = paymentCardService.activateCard(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/deactivate")
    public ResponseEntity<PaymentCardResponse> deactivateCard(@PathVariable Long id) {
        log.info("Received request to deactivate payment card with ID: {}", id);
        PaymentCardResponse response = paymentCardService.deactivateCard(id);
        return ResponseEntity.ok(response);
    }
}