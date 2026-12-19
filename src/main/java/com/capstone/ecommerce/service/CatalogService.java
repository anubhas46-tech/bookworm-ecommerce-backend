package com.capstone.ecommerce.service;

import com.capstone.ecommerce.dto.CatalogDTOs.*;
import com.capstone.ecommerce.entity.Book;
import com.capstone.ecommerce.exception.ResourceNotFoundException;
import com.capstone.ecommerce.repository.BookRepository;
import com.capstone.ecommerce.repository.BrandRepository;
import com.capstone.ecommerce.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class CatalogService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;

    public CatalogService(BookRepository bookRepository,
                          CategoryRepository categoryRepository,
                          BrandRepository brandRepository) {
        this.bookRepository = bookRepository;
        this.categoryRepository = categoryRepository;
        this.brandRepository = brandRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryDTO> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(c -> new CategoryDTO(c.getId(), c.getName(), c.getDescription()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BrandDTO> getAllBrands() {
        return brandRepository.findAll().stream()
                .map(b -> new BrandDTO(b.getId(), b.getName(), b.getCountry()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BookSummaryDTO> searchBooks(Long categoryId, Long brandId, BigDecimal minPrice, BigDecimal maxPrice, String keyword) {
        return bookRepository.searchBooks(categoryId, brandId, minPrice, maxPrice, keyword).stream()
                .map(this::toSummaryDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public BookDetailDTO getBookDetail(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));

        LocalDate tentativeDeliveryDate = LocalDate.now().plusDays(book.getDeliveryDaysEstimate());

        return new BookDetailDTO(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getPrice(),
                book.getDescription(),
                book.getStockQuantity(),
                tentativeDeliveryDate,
                book.getDeliveryDaysEstimate(),
                new CategoryDTO(book.getCategory().getId(), book.getCategory().getName(), book.getCategory().getDescription()),
                new BrandDTO(book.getBrand().getId(), book.getBrand().getName(), book.getBrand().getCountry()),
                book.getRating()
        );
    }

    @Transactional(readOnly = true)
    public List<BookSummaryDTO> getRelatedBooks(Long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + bookId));

        return bookRepository.findByCategoryIdAndIdNot(book.getCategory().getId(), bookId).stream()
                .map(this::toSummaryDTO)
                .toList();
    }

    public BookSummaryDTO toSummaryDTO(Book b) {
        return new BookSummaryDTO(
                b.getId(),
                b.getTitle(),
                b.getAuthor(),
                b.getPrice(),
                b.getCoverImageUrl(),
                b.getCategory().getName(),
                b.getBrand().getName(),
                b.getRating()
        );
    }
}
