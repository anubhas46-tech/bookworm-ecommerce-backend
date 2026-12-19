package com.capstone.ecommerce.dto;

import jakarta.validation.constraints.NotBlank;

public record AddressDTO(
        Long id,

        @NotBlank(message = "Recipient name is required")
        String recipientName,

        @NotBlank(message = "Street address is required")
        String streetAddress,

        @NotBlank(message = "City is required")
        String city,

        @NotBlank(message = "State is required")
        String state,

        @NotBlank(message = "Postal code is required")
        String postalCode,

        @NotBlank(message = "Country is required")
        String country,

        String phone,
        boolean isDefault
) {}
