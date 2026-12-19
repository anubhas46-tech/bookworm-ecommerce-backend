package com.capstone.ecommerce.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class PaymentAndRewardsDTOs {

    public record PaymentMethodDTO(
            String code,
            String displayName,
            boolean enabled
    ) {}

    public record GiftPointsDTO(
            Long userId,
            Integer availablePoints,
            BigDecimal cashEquivalent,
            Integer pointsPerDollarRate
    ) {}

    public record RedeemGiftPointsRequest(
            @NotNull(message = "User ID is required")
            Long userId,

            @NotNull(message = "Points to redeem is required")
            @Min(value = 1, message = "Must redeem at least 1 point")
            Integer pointsToRedeem,

            @NotNull(message = "Order amount is required")
            BigDecimal orderAmount
    ) {}

    public record RedemptionSummaryDTO(
            Integer pointsRedeemed,
            BigDecimal discountAmount,
            Integer remainingPoints,
            BigDecimal newOrderAmount
    ) {}
}
