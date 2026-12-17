package com.shopmate.mapper;

import com.shopmate.dto.*;
import com.shopmate.entity.*;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.List;

@Component
public class CartMapper {
    public CartResponse toResponse(Cart cart) {
        List<CartItemResponse> items = cart.getItems().stream().map(this::toItem).toList();
        int count = items.stream().mapToInt(CartItemResponse::quantity).sum();
        BigDecimal total = items.stream().map(CartItemResponse::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartResponse(items, count, total);
    }

    private CartItemResponse toItem(CartItem item) {
        Product p = item.getProduct();
        BigDecimal line = p.getEffectivePrice().multiply(BigDecimal.valueOf(item.getQuantity()));
        int available = p.isActive() ? p.getStockQuantity() : 0;
        return new CartItemResponse(item.getId(), p.getId(), p.getName(), p.getImageUrl(), p.getEffectivePrice(),
                item.getQuantity(), line, available);
    }
}
