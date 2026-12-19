package com.capstone.ecommerce.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class OrderDTOs {

    public record CheckoutRequest(
            @NotNull(message = "User ID is required")
            Long userId,

            @NotNull(message = "Delivery address ID is required")
            Long deliveryAddressId,

            @NotBlank(message = "Payment method is required")
            String paymentMethod,

            String paymentCardNumber,

            Integer pointsToRedeem
    ) {}

    public record OrderItemDTO(
            Long bookId,
            String bookTitle,
            Integer quantity,
            BigDecimal unitPrice,
            BigDecimal totalPrice
    ) {}

    public record OrderSummaryDTO(
            Long id,
            String orderNumber,
            LocalDateTime orderDate,
            BigDecimal totalAmount,
            String status,
            boolean canCancel,
            Integer totalItems
    ) {}

    public record OrderDetailDTO(
            Long id,
            String orderNumber,
            LocalDateTime orderDate,
            String status,
            List<OrderItemDTO> items,
            AddressDTO deliveryAddress,
            String paymentMethod,
            BigDecimal subtotal,
            BigDecimal pointsDiscount,
            BigDecimal totalAmount,
            LocalDate tentativeDeliveryDate,
            boolean canCancel
    ) {}

    public record OrderConfirmationDTO(
            Long orderId,
            String orderNumber,
            String confirmationMessage,
            BigDecimal totalCharged,
            LocalDate tentativeDeliveryDate,
            LocalDateTime cancellationWindowExpiry
    ) {}

    public record CancelOrderRequest(
            String reason
    ) {}

    public record OrderCancellationResponse(
            Long orderId,
            String orderNumber,
            String status,
            String message,
            LocalDateTime cancelledAt
    ) {}
}
