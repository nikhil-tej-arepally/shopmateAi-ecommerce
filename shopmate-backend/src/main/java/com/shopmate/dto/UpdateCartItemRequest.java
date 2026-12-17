package com.shopmate.dto;

import jakarta.validation.constraints.*;

public record UpdateCartItemRequest(@NotNull @Min(1) @Max(10) Integer quantity) {
}
