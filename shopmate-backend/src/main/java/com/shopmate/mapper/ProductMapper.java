package com.shopmate.mapper;

import com.shopmate.dto.*;
import com.shopmate.entity.*;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {
    public ProductResponse toResponse(Product p) {
        return new ProductResponse(p.getId(), p.getName(), p.getBrand(), p.getDescription(), p.getPrice(),
                p.getDiscountPrice(), p.getStockQuantity(), p.getRating(), p.getImageUrl(), p.getCategory().getName());
    }

    public CategoryResponse toResponse(Category c) {
        return new CategoryResponse(c.getId(), c.getName(), c.getDescription());
    }
}
