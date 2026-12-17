package com.shopmate.dto;

import com.shopmate.entity.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(Long id, OrderStatus status, PaymentStatus paymentStatus, BigDecimal totalAmount,
                            String shippingAddress, Instant createdAt, List<OrderItemResponse> items) {
}
