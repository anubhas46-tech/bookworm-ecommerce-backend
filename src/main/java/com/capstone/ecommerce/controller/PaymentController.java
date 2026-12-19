package com.capstone.ecommerce.controller;

import com.capstone.ecommerce.dto.PaymentAndRewardsDTOs.*;
import com.capstone.ecommerce.service.PaymentAndRewardsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Payment & Gift Points", description = "Payment Methods & Gift Points Redemption (Journey 10)")
public class PaymentController {

    private final PaymentAndRewardsService paymentAndRewardsService;

    public PaymentController(PaymentAndRewardsService paymentAndRewardsService) {
        this.paymentAndRewardsService = paymentAndRewardsService;
    }

    @GetMapping("/payments/methods")
    @Operation(summary = "Initiate payment with the right option (Journey 10)")
    public ResponseEntity<List<PaymentMethodDTO>> getPaymentMethods() {
        return ResponseEntity.ok(paymentAndRewardsService.getAvailablePaymentMethods());
    }

    @GetMapping("/gift-points/user/{userId}")
    @Operation(summary = "View user gift points balance and cash conversion equivalent (Journey 10)")
    public ResponseEntity<GiftPointsDTO> getGiftPoints(@PathVariable Long userId) {
        return ResponseEntity.ok(paymentAndRewardsService.getGiftPoints(userId));
    }

    @PostMapping("/gift-points/redeem")
    @Operation(summary = "Redeem gift points to apply discount on purchase (Journey 10)")
    public ResponseEntity<RedemptionSummaryDTO> redeemGiftPoints(@Valid @RequestBody RedeemGiftPointsRequest request) {
        return ResponseEntity.ok(paymentAndRewardsService.calculatePointsRedemption(request));
    }
}
