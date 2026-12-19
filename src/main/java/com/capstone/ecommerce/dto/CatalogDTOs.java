package com.capstone.ecommerce.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CatalogDTOs {

    public record CategoryDTO(
            Long id,
            String name,
            String description
    ) {}

    public record BrandDTO(
            Long id,
            String name,
            String country
    ) {}

    public record BookSummaryDTO(
            Long id,
            String title,
            String author,
            BigDecimal price,
            String coverImageUrl,
            String categoryName,
            String brandName,
            BigDecimal rating
    ) {}

    public record BookDetailDTO(
            Long id,
            String title,
            String author,
            String isbn,
            BigDecimal price,
            String description,
            Integer stockQuantity,
            LocalDate tentativeDeliveryDate,
            Integer deliveryDaysEstimate,
            CategoryDTO category,
            BrandDTO brand,
            BigDecimal rating
    ) {}
}
