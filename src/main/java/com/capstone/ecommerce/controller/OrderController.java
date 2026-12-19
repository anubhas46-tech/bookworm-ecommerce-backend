package com.capstone.ecommerce.controller;

import com.capstone.ecommerce.dto.CartDTOs.CartDTO;
import com.capstone.ecommerce.dto.OrderDTOs.*;
import com.capstone.ecommerce.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Orders", description = "Order Checkout, History, Buy In Again & 48-Hour Cancellation (Journey 2, 3, 11 & 12)")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/checkout")
    @Operation(summary = "Commit purchase and initiate payment confirmation (Journey 11 & 12)")
    public ResponseEntity<OrderConfirmationDTO> checkout(@Valid @RequestBody CheckoutRequest request) {
        OrderConfirmationDTO confirmation = orderService.checkout(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(confirmation);
    }

    @GetMapping("/history/user/{userId}")
    @Operation(summary = "User browses order history with Buy In Again capability (Journey 2 & 3)")
    public ResponseEntity<List<OrderSummaryDTO>> getUserOrderHistory(@PathVariable Long userId) {
        return ResponseEntity.ok(orderService.getUserOrderHistory(userId));
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "Get full order details including 48-hour cancellation eligibility (Journey 12)")
    public ResponseEntity<OrderDetailDTO> getOrderDetail(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderService.getOrderDetail(orderId));
    }

    @PostMapping("/{orderId}/buy-again")
    @Operation(summary = "Buy In Again feature - repopulate basket with items from previous order (Journey 2 & 3)")
    public ResponseEntity<CartDTO> buyAgain(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderService.buyAgain(orderId));
    }

    @PostMapping("/{orderId}/cancel")
    @Operation(summary = "Cancel order within 48 hours of purchase with automatic refund (Journey 12)")
    public ResponseEntity<OrderCancellationResponse> cancelOrder(
            @PathVariable Long orderId,
            @RequestBody(required = false) CancelOrderRequest request) {
        return ResponseEntity.ok(orderService.cancelOrder(orderId, request));
    }
}
