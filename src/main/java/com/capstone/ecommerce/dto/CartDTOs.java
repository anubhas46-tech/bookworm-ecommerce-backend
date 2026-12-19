package com.capstone.ecommerce.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class CartDTOs {

    public record CartItemDTO(
            Long id,
            Long bookId,
            String bookTitle,
            String bookAuthor,
            BigDecimal unitPrice,
            Integer quantity,
            BigDecimal totalPrice,
            LocalDate tentativeDeliveryDate
    ) {}

    public record CartDTO(
            Long userId,
            List<CartItemDTO> items,
            Integer totalItems,
            BigDecimal subtotal,
            BigDecimal tax,
            BigDecimal estimatedTotal
    ) {}

    public record AddToCartRequest(
            @NotNull(message = "Book ID is required")
            Long bookId,

            @NotNull(message = "Quantity is required")
            @Min(value = 1, message = "Quantity must be at least 1")
            Integer quantity
    ) {}

    public record UpdateCartItemRequest(
            @NotNull(message = "Quantity is required")
            @Min(value = 1, message = "Quantity must be at least 1")
            Integer quantity
    ) {}
}
