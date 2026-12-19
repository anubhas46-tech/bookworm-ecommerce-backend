package com.capstone.ecommerce.service;

import com.capstone.ecommerce.dto.PaymentAndRewardsDTOs.*;
import com.capstone.ecommerce.entity.GiftPointAccount;
import com.capstone.ecommerce.entity.Order;
import com.capstone.ecommerce.entity.PaymentTransaction;
import com.capstone.ecommerce.entity.User;
import com.capstone.ecommerce.exception.BusinessException;
import com.capstone.ecommerce.exception.ResourceNotFoundException;
import com.capstone.ecommerce.repository.GiftPointRepository;
import com.capstone.ecommerce.repository.PaymentTransactionRepository;
import com.capstone.ecommerce.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentAndRewardsService {

    private static final int POINTS_PER_DOLLAR = 100;
    private static final int REWARD_POINTS_EARN_RATE = 10; // 10 points per dollar spent

    private final GiftPointRepository giftPointRepository;
    private final UserRepository userRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;

    public PaymentAndRewardsService(GiftPointRepository giftPointRepository,
                                    UserRepository userRepository,
                                    PaymentTransactionRepository paymentTransactionRepository) {
        this.giftPointRepository = giftPointRepository;
        this.userRepository = userRepository;
        this.paymentTransactionRepository = paymentTransactionRepository;
    }

    public List<PaymentMethodDTO> getAvailablePaymentMethods() {
        return List.of(
                new PaymentMethodDTO("CREDIT_CARD", "Credit Card (Visa / Mastercard / Amex)", true),
                new PaymentMethodDTO("DEBIT_CARD", "Debit Card (Direct Bank Debit)", true),
                new PaymentMethodDTO("NET_BANKING", "NetBanking (All major banks)", true),
                new PaymentMethodDTO("UPI", "Unified Payments Interface (UPI)", true)
        );
    }

    @Transactional(readOnly = true)
    public GiftPointsDTO getGiftPoints(Long userId) {
        GiftPointAccount account = giftPointRepository.findByUserId(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
                    return giftPointRepository.save(new GiftPointAccount(user, 500));
                });

        BigDecimal cashEquivalent = BigDecimal.valueOf(account.getAvailablePoints())
                .divide(BigDecimal.valueOf(POINTS_PER_DOLLAR), 2, RoundingMode.HALF_UP);

        return new GiftPointsDTO(userId, account.getAvailablePoints(), cashEquivalent, POINTS_PER_DOLLAR);
    }

    @Transactional
    public RedemptionSummaryDTO calculatePointsRedemption(RedeemGiftPointsRequest request) {
        GiftPointAccount account = giftPointRepository.findByUserId(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException("Gift points account not found for user: " + request.userId()));

        if (request.pointsToRedeem() > account.getAvailablePoints()) {
            throw new BusinessException("Requested points (" + request.pointsToRedeem() + ") exceed available balance (" + account.getAvailablePoints() + ")");
        }

        BigDecimal discount = BigDecimal.valueOf(request.pointsToRedeem())
                .divide(BigDecimal.valueOf(POINTS_PER_DOLLAR), 2, RoundingMode.HALF_UP);

        if (discount.compareTo(request.orderAmount()) > 0) {
            discount = request.orderAmount();
        }

        BigDecimal newAmount = request.orderAmount().subtract(discount).setScale(2, RoundingMode.HALF_UP);
        int remaining = account.getAvailablePoints() - request.pointsToRedeem();

        return new RedemptionSummaryDTO(request.pointsToRedeem(), discount, remaining, newAmount);
    }

    @Transactional
    public void deductGiftPoints(Long userId, int pointsToDeduct) {
        if (pointsToDeduct <= 0) return;

        GiftPointAccount account = giftPointRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Gift points account not found for user: " + userId));

        if (pointsToDeduct > account.getAvailablePoints()) {
            throw new BusinessException("Insufficient gift points to redeem");
        }

        account.setAvailablePoints(account.getAvailablePoints() - pointsToDeduct);
        account.setUpdatedAt(LocalDateTime.now());
        giftPointRepository.save(account);
    }

    @Transactional
    public void creditGiftPoints(Long userId, int pointsToCredit) {
        if (pointsToCredit <= 0) return;

        GiftPointAccount account = giftPointRepository.findByUserId(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
                    return new GiftPointAccount(user, 0);
                });

        account.setAvailablePoints(account.getAvailablePoints() + pointsToCredit);
        account.setTotalEarned(account.getTotalEarned() + pointsToCredit);
        account.setUpdatedAt(LocalDateTime.now());
        giftPointRepository.save(account);
    }

    /** Returns redeemed points to the balance (e.g. on cancellation). Not counted as newly earned. */
    @Transactional
    public void refundGiftPoints(Long userId, int pointsToRefund) {
        if (pointsToRefund <= 0) return;

        GiftPointAccount account = giftPointRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Gift points account not found for user: " + userId));

        account.setAvailablePoints(account.getAvailablePoints() + pointsToRefund);
        account.setUpdatedAt(LocalDateTime.now());
        giftPointRepository.save(account);
    }

    /** Converts a cash discount back into the number of points that paid for it. */
    public int pointsForDiscount(BigDecimal discountAmount) {
        if (discountAmount == null) return 0;
        return discountAmount.multiply(BigDecimal.valueOf(POINTS_PER_DOLLAR)).intValue();
    }

    @Transactional
    public PaymentTransaction processPayment(Order order, String paymentMethod, BigDecimal amount) {
        String transactionRef = "TXN-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        PaymentTransaction txn = new PaymentTransaction(
                order,
                paymentMethod,
                amount,
                transactionRef,
                PaymentTransaction.PaymentStatus.SUCCESS
        );
        return paymentTransactionRepository.save(txn);
    }

    public int calculatePointsEarned(BigDecimal orderTotal) {
        return orderTotal.intValue() * REWARD_POINTS_EARN_RATE;
    }
}
