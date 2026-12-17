package com.shopmate.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderCancelledEvent(String eventId, Long orderId, Long userId, BigDecimal totalAmount, Instant occurredAt) implements DomainEvent {

    public static OrderCancelledEvent of(Long orderId, Long userId, BigDecimal totalAmount) {
        return new OrderCancelledEvent(UUID.randomUUID().toString(), orderId, userId, totalAmount, Instant.now());
    }

    @Override
    public String topic() {
        return Topics.ORDER_CANCELLED;
    }

    @Override
    public String key() {
        return String.valueOf(orderId);
    }
}
