package com.capstone.ecommerce.controller;

import com.capstone.ecommerce.dto.CatalogDTOs.*;
import com.capstone.ecommerce.service.CatalogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Catalogue", description = "Product Catalogue, Categories, Brands & Details (Journey 5, 6 & 7)")
public class BookCatalogController {

    private final CatalogService catalogService;

    public BookCatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/categories")
    @Operation(summary = "Select category of products (Journey 5)")
    public ResponseEntity<List<CategoryDTO>> getCategories() {
        return ResponseEntity.ok(catalogService.getAllCategories());
    }

    @GetMapping("/brands")
    @Operation(summary = "Browse the brands/publishers (Journey 6)")
    public ResponseEntity<List<BrandDTO>> getBrands() {
        return ResponseEntity.ok(catalogService.getAllBrands());
    }

    @GetMapping("/books")
    @Operation(summary = "Access product catalogue with category/brand filtering and search (Journey 3 & 5)")
    public ResponseEntity<List<BookSummaryDTO>> searchBooks(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String keyword) {
        return ResponseEntity.ok(catalogService.searchBooks(categoryId, brandId, minPrice, maxPrice, keyword));
    }

    @GetMapping("/books/{id}")
    @Operation(summary = "Select product tagged with tentative delivery date (Journey 7)")
    public ResponseEntity<BookDetailDTO> getBookDetail(@PathVariable Long id) {
        return ResponseEntity.ok(catalogService.getBookDetail(id));
    }

    @GetMapping("/books/{id}/related")
    @Operation(summary = "Related products appear for selection (Journey 7)")
    public ResponseEntity<List<BookSummaryDTO>> getRelatedBooks(@PathVariable Long id) {
        return ResponseEntity.ok(catalogService.getRelatedBooks(id));
    }
}
