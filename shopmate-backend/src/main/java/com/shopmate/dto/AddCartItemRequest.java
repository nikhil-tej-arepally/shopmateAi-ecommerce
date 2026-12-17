package com.shopmate.dto;

import jakarta.validation.constraints.*;

public record AddCartItemRequest(@NotNull Long productId, @NotNull @Min(1) @Max(10) Integer quantity) {
}
