package com.shopmate.dto;

import com.shopmate.entity.*;
import java.time.Instant;
import java.util.List;

public record TrackingResponse(Long orderId, OrderStatus status, PaymentStatus paymentStatus, Instant placedAt,
                               Instant updatedAt, List<Step> steps) {

    public record Step(OrderStatus status, boolean completed) {
    }
}
