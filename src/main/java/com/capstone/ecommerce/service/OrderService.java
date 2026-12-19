package com.capstone.ecommerce.service;

import com.capstone.ecommerce.dto.AddressDTO;
import com.capstone.ecommerce.dto.CartDTOs.AddToCartRequest;
import com.capstone.ecommerce.dto.CartDTOs.CartDTO;
import com.capstone.ecommerce.dto.OrderDTOs.*;
import com.capstone.ecommerce.dto.PaymentAndRewardsDTOs.RedeemGiftPointsRequest;
import com.capstone.ecommerce.dto.PaymentAndRewardsDTOs.RedemptionSummaryDTO;
import com.capstone.ecommerce.entity.*;
import com.capstone.ecommerce.exception.BusinessException;
import com.capstone.ecommerce.exception.ResourceNotFoundException;
import com.capstone.ecommerce.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final AddressRepository addressRepository;
    private final UserRepository userRepository;
    private final PaymentAndRewardsService paymentAndRewardsService;
    private final CartService cartService;
    private final AddressService addressService;

    public OrderService(OrderRepository orderRepository,
                        OrderItemRepository orderItemRepository,
                        CartRepository cartRepository,
                        CartItemRepository cartItemRepository,
                        AddressRepository addressRepository,
                        UserRepository userRepository,
                        PaymentAndRewardsService paymentAndRewardsService,
                        CartService cartService,
                        AddressService addressService) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
        this.paymentAndRewardsService = paymentAndRewardsService;
        this.cartService = cartService;
        this.addressService = addressService;
    }

    @Transactional
    public OrderConfirmationDTO checkout(CheckoutRequest request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.userId()));

        Address address = addressRepository.findById(request.deliveryAddressId())
                .orElseThrow(() -> new ResourceNotFoundException("Delivery address not found: " + request.deliveryAddressId()));

        if (!address.getUser().getId().equals(user.getId())) {
            throw new BusinessException("Selected address does not belong to user");
        }

        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new BusinessException("Shopping cart is empty"));

        if (cart.getItems().isEmpty()) {
            throw new BusinessException("Cannot checkout: Shopping basket is empty");
        }

        // Calculate Subtotal & Tax
        BigDecimal subtotal = cart.getItems().stream()
                .map(CartItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal tax = subtotal.multiply(BigDecimal.valueOf(0.08)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal orderTotal = subtotal.add(tax).setScale(2, RoundingMode.HALF_UP);

        // Handle Gift Points Redemption
        BigDecimal discount = BigDecimal.ZERO;
        int pointsRedeemed = 0;
        if (request.pointsToRedeem() != null && request.pointsToRedeem() > 0) {
            RedemptionSummaryDTO redemption = paymentAndRewardsService.calculatePointsRedemption(
                    new RedeemGiftPointsRequest(user.getId(), request.pointsToRedeem(), orderTotal)
            );
            discount = redemption.discountAmount();
            pointsRedeemed = redemption.pointsRedeemed();
            paymentAndRewardsService.deductGiftPoints(user.getId(), pointsRedeemed);
        }

        BigDecimal finalChargedAmount = orderTotal.subtract(discount).setScale(2, RoundingMode.HALF_UP);

        // Calculate delivery date estimate based on max deliveryDaysEstimate among items
        int maxDeliveryDays = cart.getItems().stream()
                .mapToInt(item -> item.getBook().getDeliveryDaysEstimate())
                .max()
                .orElse(3);
        LocalDate tentativeDeliveryDate = LocalDate.now().plusDays(maxDeliveryDays);

        // Create Order
        Order order = new Order();
        order.setOrderNumber("ORD-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase());
        order.setUser(user);
        order.setDeliveryAddress(address);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(Order.OrderStatus.CONFIRMED);
        order.setSubtotal(subtotal);
        order.setTaxAmount(tax);
        order.setPointsDiscount(discount);
        order.setTotalAmount(finalChargedAmount);
        order.setPaymentMethod(request.paymentMethod());
        order.setTentativeDeliveryDate(tentativeDeliveryDate);

        order = orderRepository.save(order);

        // Convert CartItems to OrderItems and deduct stock
        for (CartItem cartItem : cart.getItems()) {
            OrderItem orderItem = new OrderItem(order, cartItem.getBook(), cartItem.getQuantity(), cartItem.getUnitPrice());
            orderItemRepository.save(orderItem);

            Book book = cartItem.getBook();
            book.setStockQuantity(Math.max(0, book.getStockQuantity() - cartItem.getQuantity()));
        }

        // Process Payment Transaction
        paymentAndRewardsService.processPayment(order, request.paymentMethod(), finalChargedAmount);

        // Credit new reward points earned from purchase
        int pointsEarned = paymentAndRewardsService.calculatePointsEarned(finalChargedAmount);
        paymentAndRewardsService.creditGiftPoints(user.getId(), pointsEarned);

        // Clear user basket
        cartItemRepository.deleteByCartId(cart.getId());
        cart.getItems().clear();

        return new OrderConfirmationDTO(
                order.getId(),
                order.getOrderNumber(),
                "Thank you for your purchase! Your order has been placed successfully.",
                finalChargedAmount,
                tentativeDeliveryDate,
                order.getOrderDate().plusHours(48)
        );
    }

    @Transactional(readOnly = true)
    public List<OrderSummaryDTO> getUserOrderHistory(Long userId) {
        return orderRepository.findByUserIdOrderByOrderDateDesc(userId).stream()
                .map(this::toSummaryDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderDetailDTO getOrderDetail(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        List<OrderItemDTO> itemDTOs = orderItemRepository.findByOrderId(order.getId()).stream()
                .map(item -> new OrderItemDTO(
                        item.getBook().getId(),
                        item.getBook().getTitle(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getTotalPrice()
                ))
                .toList();

        AddressDTO addressDTO = addressService.toDTO(order.getDeliveryAddress());

        return new OrderDetailDTO(
                order.getId(),
                order.getOrderNumber(),
                order.getOrderDate(),
                order.getStatus().name(),
                itemDTOs,
                addressDTO,
                order.getPaymentMethod(),
                order.getSubtotal(),
                order.getPointsDiscount(),
                order.getTotalAmount(),
                order.getTentativeDeliveryDate(),
                order.isEligibleForCancellation()
        );
    }

    @Transactional
    public CartDTO buyAgain(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        Long userId = order.getUser().getId();
        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);

        for (OrderItem item : items) {
            cartService.addToCart(userId, new AddToCartRequest(item.getBook().getId(), item.getQuantity()));
        }

        return cartService.getCartDTO(userId);
    }

    @Transactional
    public OrderCancellationResponse cancelOrder(Long orderId, CancelOrderRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        if (!order.isEligibleForCancellation()) {
            throw new BusinessException("Order cannot be cancelled. Cancellation is only allowed within 48 hours of purchase for unshipped orders.");
        }

        order.setStatus(Order.OrderStatus.CANCELLED);
        order.setCancelledAt(LocalDateTime.now());
        order.setCancellationReason(request != null ? request.reason() : "Customer requested cancellation within 48 hours");
        orderRepository.save(order);

        // Restore stock
        List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
        for (OrderItem item : items) {
            Book book = item.getBook();
            book.setStockQuantity(book.getStockQuantity() + item.getQuantity());
        }

        // Give back any gift points that were redeemed on this order
        int pointsToRefund = paymentAndRewardsService.pointsForDiscount(order.getPointsDiscount());
        paymentAndRewardsService.refundGiftPoints(order.getUser().getId(), pointsToRefund);

        return new OrderCancellationResponse(
                order.getId(),
                order.getOrderNumber(),
                "CANCELLED",
                "Your order has been successfully cancelled within the 48-hour policy window. Refund initiated.",
                order.getCancelledAt()
        );
    }

    public OrderSummaryDTO toSummaryDTO(Order o) {
        List<OrderItem> items = orderItemRepository.findByOrderId(o.getId());
        int totalItems = items.stream().mapToInt(OrderItem::getQuantity).sum();

        return new OrderSummaryDTO(
                o.getId(),
                o.getOrderNumber(),
                o.getOrderDate(),
                o.getTotalAmount(),
                o.getStatus().name(),
                o.isEligibleForCancellation(),
                totalItems
        );
    }
}
