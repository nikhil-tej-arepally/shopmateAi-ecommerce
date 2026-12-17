package com.shopmate.dto;

import java.math.BigDecimal;

public record ProductFilter(String keyword, String category, BigDecimal minPrice, BigDecimal maxPrice,
                            String brand, Double minRating) {
}
