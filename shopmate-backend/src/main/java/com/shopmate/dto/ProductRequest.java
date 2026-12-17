package com.shopmate.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductRequest(
        @NotBlank @Size(max = 200) String name,
        @NotBlank @Size(max = 100) String brand,
        @Size(max = 2000) String description,
        @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal price,
        @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal discountPrice,
        @NotNull @Min(0) Integer stockQuantity,
        @DecimalMin("0.0") @DecimalMax("5.0") Double rating,
        @Size(max = 1000) String imageUrl,
        @NotNull Long categoryId) {
}
