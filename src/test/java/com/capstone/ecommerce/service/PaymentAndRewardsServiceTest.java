package com.capstone.ecommerce.service;

import com.capstone.ecommerce.dto.PaymentAndRewardsDTOs.*;
import com.capstone.ecommerce.entity.GiftPointAccount;
import com.capstone.ecommerce.entity.User;
import com.capstone.ecommerce.exception.BusinessException;
import com.capstone.ecommerce.repository.GiftPointRepository;
import com.capstone.ecommerce.repository.PaymentTransactionRepository;
import com.capstone.ecommerce.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentAndRewardsServiceTest {

    @Mock
    private GiftPointRepository giftPointRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PaymentTransactionRepository paymentTransactionRepository;

    @InjectMocks
    private PaymentAndRewardsService paymentAndRewardsService;

    private User testUser;
    private GiftPointAccount giftPointAccount;

    @BeforeEach
    void setUp() {
        testUser = new User("Alice", "alice@example.com", "hash");
        testUser.setId(1L);

        giftPointAccount = new GiftPointAccount(testUser, 500); // 500 points = $5.00
    }

    @Test
    @DisplayName("Journey 10: Supported payment methods are retrieved")
    void testGetPaymentMethods() {
        List<PaymentMethodDTO> methods = paymentAndRewardsService.getAvailablePaymentMethods();
        assertFalse(methods.isEmpty());
        assertTrue(methods.stream().anyMatch(m -> m.code().equals("CREDIT_CARD")));
        assertTrue(methods.stream().anyMatch(m -> m.code().equals("DEBIT_CARD")));
    }

    @Test
    @DisplayName("Journey 12: Refunded gift points are added back to the balance and converted from cash at 100 points per dollar")
    void testRefundGiftPointsRestoresBalance() {
        when(giftPointRepository.findByUserId(1L)).thenReturn(Optional.of(giftPointAccount));

        assertEquals(200, paymentAndRewardsService.pointsForDiscount(BigDecimal.valueOf(2.00)));
        assertEquals(0, paymentAndRewardsService.pointsForDiscount(null));

        paymentAndRewardsService.refundGiftPoints(1L, 200);

        assertEquals(700, giftPointAccount.getAvailablePoints()); // 500 + 200 refunded
        verify(giftPointRepository).save(giftPointAccount);
    }

    @Test
    @DisplayName("Journey 10: Gift points redemption calculates correct discount amount")
    void testCalculatePointsRedemptionSuccess() {
        when(giftPointRepository.findByUserId(1L)).thenReturn(Optional.of(giftPointAccount));

        RedeemGiftPointsRequest request = new RedeemGiftPointsRequest(1L, 200, BigDecimal.valueOf(50.00));
        RedemptionSummaryDTO summary = paymentAndRewardsService.calculatePointsRedemption(request);

        assertNotNull(summary);
        assertEquals(200, summary.pointsRedeemed());
        assertEquals(BigDecimal.valueOf(2.00).setScale(2), summary.discountAmount());
        assertEquals(300, summary.remainingPoints());
        assertEquals(BigDecimal.valueOf(48.00).setScale(2), summary.newOrderAmount());
    }

    @Test
    @DisplayName("Journey 10: Gift points redemption fails when requesting more than available points")
    void testRedeemPointsExcessiveThrowsException() {
        when(giftPointRepository.findByUserId(1L)).thenReturn(Optional.of(giftPointAccount));

        RedeemGiftPointsRequest request = new RedeemGiftPointsRequest(1L, 1000, BigDecimal.valueOf(50.00));
        assertThrows(BusinessException.class, () ->
                paymentAndRewardsService.calculatePointsRedemption(request)
        );
    }
}
