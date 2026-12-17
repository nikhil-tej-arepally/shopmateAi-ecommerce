package com.shopmate.dto;

import java.math.BigDecimal;

public record ProductResponse(Long id, String name, String brand, String description, BigDecimal price,
                              BigDecimal discountPrice, int stockQuantity, double rating, String imageUrl,
                              String category) {
}
