package com.capstone.ecommerce.service;

import com.capstone.ecommerce.dto.CatalogDTOs.BookSummaryDTO;
import com.capstone.ecommerce.entity.Book;
import com.capstone.ecommerce.entity.Order;
import com.capstone.ecommerce.entity.OrderItem;
import com.capstone.ecommerce.repository.BookRepository;
import com.capstone.ecommerce.repository.OrderItemRepository;
import com.capstone.ecommerce.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecommendationService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final BookRepository bookRepository;
    private final CatalogService catalogService;

    public RecommendationService(OrderRepository orderRepository,
                                  OrderItemRepository orderItemRepository,
                                  BookRepository bookRepository,
                                  CatalogService catalogService) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.bookRepository = bookRepository;
        this.catalogService = catalogService;
    }

    @Transactional(readOnly = true)
    public List<BookSummaryDTO> getRecommendationsForUser(Long userId) {
        List<Order> userOrders = orderRepository.findByUserIdOrderByOrderDateDesc(userId);

        if (userOrders.isEmpty()) {
            // New user or no orders yet: return top-rated books across store
            return bookRepository.findTop5ByOrderByRatingDesc().stream()
                    .map(catalogService::toSummaryDTO)
                    .toList();
        }

        // Collect all book IDs previously purchased and their category IDs
        Set<Long> purchasedBookIds = new HashSet<>();
        Set<Long> preferredCategoryIds = new LinkedHashSet<>();

        for (Order order : userOrders) {
            List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
            for (OrderItem item : items) {
                purchasedBookIds.add(item.getBook().getId());
                preferredCategoryIds.add(item.getBook().getCategory().getId());
            }
        }

        // Recommend top books from preferred categories that have not yet been purchased
        List<Book> recommendedBooks = new ArrayList<>();
        for (Long categoryId : preferredCategoryIds) {
            List<Book> categoryTop = bookRepository.findTop5ByCategoryIdOrderByRatingDesc(categoryId);
            for (Book b : categoryTop) {
                if (!purchasedBookIds.contains(b.getId()) && !recommendedBooks.contains(b)) {
                    recommendedBooks.add(b);
                }
            }
        }

        // If list is small, top up with general top-rated books
        if (recommendedBooks.size() < 4) {
            List<Book> globalTop = bookRepository.findTop5ByOrderByRatingDesc();
            for (Book b : globalTop) {
                if (!purchasedBookIds.contains(b.getId()) && !recommendedBooks.contains(b)) {
                    recommendedBooks.add(b);
                }
            }
        }

        return recommendedBooks.stream()
                .limit(6)
                .map(catalogService::toSummaryDTO)
                .collect(Collectors.toList());
    }
}
