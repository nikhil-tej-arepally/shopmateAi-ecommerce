package com.shopmate.mapper;

import com.shopmate.dto.*;
import com.shopmate.entity.*;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class OrderMapper {
    public OrderResponse toResponse(Order o) {
        return new OrderResponse(o.getId(), o.getStatus(), o.getPaymentStatus(), o.getTotalAmount(),
                o.getShippingAddress(), o.getCreatedAt(),
                o.getItems().stream().map(i -> new OrderItemResponse(i.getProductId(), i.getProductName(),
                        i.getUnitPrice(), i.getQuantity(),
                        i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())))).toList());
    }
}
