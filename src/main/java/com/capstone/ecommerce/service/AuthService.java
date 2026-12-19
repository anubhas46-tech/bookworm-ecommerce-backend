package com.capstone.ecommerce.service;

import com.capstone.ecommerce.dto.AuthDTOs.AuthResponse;
import com.capstone.ecommerce.dto.AuthDTOs.LoginRequest;
import com.capstone.ecommerce.dto.AuthDTOs.RegisterRequest;
import com.capstone.ecommerce.entity.Cart;
import com.capstone.ecommerce.entity.GiftPointAccount;
import com.capstone.ecommerce.entity.User;
import com.capstone.ecommerce.exception.AuthenticationException;
import com.capstone.ecommerce.exception.BusinessException;
import com.capstone.ecommerce.repository.CartRepository;
import com.capstone.ecommerce.repository.GiftPointRepository;
import com.capstone.ecommerce.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final GiftPointRepository giftPointRepository;
    private final CartRepository cartRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,
                       GiftPointRepository giftPointRepository,
                       CartRepository cartRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.giftPointRepository = giftPointRepository;
        this.cartRepository = cartRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email().toLowerCase().trim())) {
            throw new BusinessException("A user with this email already exists: " + request.email());
        }

        User user = new User(
                request.fullName().trim(),
                request.email().toLowerCase().trim(),
                passwordEncoder.encode(request.password())
        );
        user = userRepository.save(user);

        // Initialize gift point account with 500 welcome points
        GiftPointAccount giftPoints = new GiftPointAccount(user, 500);
        giftPointRepository.save(giftPoints);

        // Initialize user cart
        cartRepository.save(new Cart(user));

        String token = "TOKEN-" + UUID.randomUUID();
        return new AuthResponse(user.getId(), user.getFullName(), user.getEmail(), token, giftPoints.getAvailablePoints());
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email().toLowerCase().trim())
                .orElseThrow(() -> new AuthenticationException("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new AuthenticationException("Invalid email or password");
        }

        int points = giftPointRepository.findByUserId(user.getId())
                .map(GiftPointAccount::getAvailablePoints)
                .orElse(0);

        String token = "TOKEN-" + UUID.randomUUID();
        return new AuthResponse(user.getId(), user.getFullName(), user.getEmail(), token, points);
    }
}
