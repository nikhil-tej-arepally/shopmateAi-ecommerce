package com.shopmate.dto;

import jakarta.validation.constraints.*;

public record StockUpdateRequest(@NotNull @Min(0) Integer stockQuantity) {
}
