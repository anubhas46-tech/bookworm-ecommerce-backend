package com.capstone.ecommerce.service;

import com.capstone.ecommerce.dto.CartDTOs.CartDTO;
import com.capstone.ecommerce.dto.OrderDTOs.*;
import com.capstone.ecommerce.entity.*;
import com.capstone.ecommerce.exception.BusinessException;
import com.capstone.ecommerce.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private AddressRepository addressRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PaymentAndRewardsService paymentAndRewardsService;

    @Mock
    private CartService cartService;

    @Mock
    private AddressService addressService;

    @InjectMocks
    private OrderService orderService;

    private User testUser;
    private Address testAddress;
    private Book testBook;
    private Order recentOrder;
    private Order oldOrder;

    @BeforeEach
    void setUp() {
        testUser = new User("Alice Johnson", "alice@example.com", "hash");
        testUser.setId(1L);

        testAddress = new Address(testUser, "Alice", "100 Tech Way", "Austin", "TX", "78701", "USA", "555-0100", true);
        testAddress.setId(10L);

        Category cat = new Category("AI", "Books on AI");
        cat.setId(1L);
        Brand brand = new Brand("O'Reilly", "USA");
        brand.setId(1L);

        testBook = new Book("DDIA", "Martin K", "12345", BigDecimal.valueOf(45.00), "Desc", 20, "/img.jpg", BigDecimal.valueOf(4.9), 3, cat, brand);
        testBook.setId(100L);

        // Order created 12 hours ago (within 48 hours)
        recentOrder = new Order();
        recentOrder.setId(1L);
        recentOrder.setOrderNumber("ORD-RECENT-001");
        recentOrder.setUser(testUser);
        recentOrder.setDeliveryAddress(testAddress);
        recentOrder.setOrderDate(LocalDateTime.now().minusHours(12));
        recentOrder.setStatus(Order.OrderStatus.CONFIRMED);
        recentOrder.setSubtotal(BigDecimal.valueOf(45.00));
        recentOrder.setTotalAmount(BigDecimal.valueOf(48.60));

        // Order created 72 hours ago (past 48 hours)
        oldOrder = new Order();
        oldOrder.setId(2L);
        oldOrder.setOrderNumber("ORD-OLD-002");
        oldOrder.setUser(testUser);
        oldOrder.setDeliveryAddress(testAddress);
        oldOrder.setOrderDate(LocalDateTime.now().minusHours(72));
        oldOrder.setStatus(Order.OrderStatus.CONFIRMED);
        oldOrder.setSubtotal(BigDecimal.valueOf(45.00));
        oldOrder.setTotalAmount(BigDecimal.valueOf(48.60));
    }

    @Test
    @DisplayName("Journey 12: Order cancellation succeeds when within 48-hour policy window")
    void testCancelOrderWithin48Hours() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(recentOrder));
        when(orderItemRepository.findByOrderId(1L)).thenReturn(List.of(new OrderItem(recentOrder, testBook, 1, testBook.getPrice())));

        OrderCancellationResponse response = orderService.cancelOrder(1L, new CancelOrderRequest("Changed mind"));

        assertNotNull(response);
        assertEquals("CANCELLED", response.status());
        assertEquals(Order.OrderStatus.CANCELLED, recentOrder.getStatus());
        verify(orderRepository).save(recentOrder);
    }

    @Test
    @DisplayName("Journey 12: Cancelling an order refunds the gift points redeemed at checkout")
    void testCancelOrderRefundsRedeemedGiftPoints() {
        recentOrder.setPointsDiscount(BigDecimal.valueOf(2.00)); // 200 points redeemed at 100 pts = $1.00
        when(orderRepository.findById(1L)).thenReturn(Optional.of(recentOrder));
        when(orderItemRepository.findByOrderId(1L)).thenReturn(List.of(new OrderItem(recentOrder, testBook, 1, testBook.getPrice())));
        when(paymentAndRewardsService.pointsForDiscount(BigDecimal.valueOf(2.00))).thenReturn(200);

        orderService.cancelOrder(1L, new CancelOrderRequest("Changed mind"));

        verify(paymentAndRewardsService).refundGiftPoints(1L, 200);
    }

    @Test
    @DisplayName("Journey 12: Order cancellation fails with BusinessException when after 48-hour window")
    void testCancelOrderAfter48HoursThrowsException() {
        when(orderRepository.findById(2L)).thenReturn(Optional.of(oldOrder));

        BusinessException exception = assertThrows(BusinessException.class, () ->
                orderService.cancelOrder(2L, new CancelOrderRequest("Changed mind"))
        );

        assertTrue(exception.getMessage().contains("48 hours"));
        verify(orderRepository, never()).save(oldOrder);
    }

    @Test
    @DisplayName("Journey 3: Buy In Again re-adds previous order items to user basket")
    void testBuyAgainFeature() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(recentOrder));
        when(orderItemRepository.findByOrderId(1L)).thenReturn(List.of(new OrderItem(recentOrder, testBook, 2, testBook.getPrice())));
        when(cartService.getCartDTO(1L)).thenReturn(new CartDTO(1L, List.of(), 2, BigDecimal.valueOf(90.00), BigDecimal.valueOf(7.20), BigDecimal.valueOf(97.20)));

        CartDTO result = orderService.buyAgain(1L);

        assertNotNull(result);
        verify(cartService).addToCart(eq(1L), any());
        verify(cartService).getCartDTO(1L);
    }
}
