package com.shopmate.dto;

import jakarta.validation.constraints.*;

public record CreateOrderRequest(
        @NotBlank @Size(max = 500) String shippingAddress,
        @AssertTrue(message = "must be true: the customer has to confirm the order") boolean confirmed) {
}
