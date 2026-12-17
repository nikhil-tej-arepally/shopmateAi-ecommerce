package com.shopmate.dto;

import java.math.BigDecimal;

public record CartItemResponse(Long cartItemId, Long productId, String name, String imageUrl, BigDecimal unitPrice,
                               int quantity, BigDecimal lineTotal, int availableStock) {
}
