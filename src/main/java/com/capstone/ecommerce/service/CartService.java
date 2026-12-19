package com.capstone.ecommerce.service;

import com.capstone.ecommerce.dto.CartDTOs.*;
import com.capstone.ecommerce.entity.Book;
import com.capstone.ecommerce.entity.Cart;
import com.capstone.ecommerce.entity.CartItem;
import com.capstone.ecommerce.entity.User;
import com.capstone.ecommerce.exception.BusinessException;
import com.capstone.ecommerce.exception.ResourceNotFoundException;
import com.capstone.ecommerce.repository.BookRepository;
import com.capstone.ecommerce.repository.CartItemRepository;
import com.capstone.ecommerce.repository.CartRepository;
import com.capstone.ecommerce.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public CartService(CartRepository cartRepository,
                       CartItemRepository cartItemRepository,
                       BookRepository bookRepository,
                       UserRepository userRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
                    return cartRepository.save(new Cart(user));
                });
    }

    @Transactional
    public CartDTO getCartDTO(Long userId) {
        Cart cart = getOrCreateCart(userId);
        return mapToDTO(cart);
    }

    @Transactional
    public CartDTO addToCart(Long userId, AddToCartRequest request) {
        Cart cart = getOrCreateCart(userId);
        Book book = bookRepository.findById(request.bookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + request.bookId()));

        if (book.getStockQuantity() < request.quantity()) {
            throw new BusinessException("Requested quantity (" + request.quantity() + ") exceeds available stock (" + book.getStockQuantity() + ")");
        }

        CartItem item = cartItemRepository.findByCartIdAndBookId(cart.getId(), book.getId())
                .orElseGet(() -> new CartItem(cart, book, 0, book.getPrice()));

        item.setQuantity(item.getQuantity() + request.quantity());
        item.setUnitPrice(book.getPrice());
        cartItemRepository.save(item);

        cart.setUpdatedAt(LocalDateTime.now());
        cartRepository.save(cart);

        return mapToDTO(getOrCreateCart(userId));
    }

    @Transactional
    public CartDTO updateCartItem(Long userId, Long itemId, UpdateCartItemRequest request) {
        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found with id: " + itemId));

        if (!item.getCart().getUser().getId().equals(userId)) {
            throw new BusinessException("Cart item does not belong to user");
        }

        if (item.getBook().getStockQuantity() < request.quantity()) {
            throw new BusinessException("Requested quantity exceeds available stock (" + item.getBook().getStockQuantity() + ")");
        }

        item.setQuantity(request.quantity());
        cartItemRepository.save(item);

        return mapToDTO(getOrCreateCart(userId));
    }

    @Transactional
    public CartDTO removeCartItem(Long userId, Long itemId) {
        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found with id: " + itemId));

        if (!item.getCart().getUser().getId().equals(userId)) {
            throw new BusinessException("Cart item does not belong to user");
        }

        cartItemRepository.delete(item);
        return mapToDTO(getOrCreateCart(userId));
    }

    @Transactional
    public void clearCart(Long cartId) {
        cartItemRepository.deleteByCartId(cartId);
    }

    public CartDTO mapToDTO(Cart cart) {
        List<CartItemDTO> itemDTOs = cart.getItems().stream()
                .map(item -> new CartItemDTO(
                        item.getId(),
                        item.getBook().getId(),
                        item.getBook().getTitle(),
                        item.getBook().getAuthor(),
                        item.getUnitPrice(),
                        item.getQuantity(),
                        item.getTotalPrice(),
                        LocalDate.now().plusDays(item.getBook().getDeliveryDaysEstimate())
                ))
                .toList();

        int totalItems = itemDTOs.stream().mapToInt(CartItemDTO::quantity).sum();
        BigDecimal subtotal = itemDTOs.stream()
                .map(CartItemDTO::totalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal tax = subtotal.multiply(BigDecimal.valueOf(0.08)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal estimatedTotal = subtotal.add(tax).setScale(2, RoundingMode.HALF_UP);

        return new CartDTO(cart.getUser().getId(), itemDTOs, totalItems, subtotal, tax, estimatedTotal);
    }
}
