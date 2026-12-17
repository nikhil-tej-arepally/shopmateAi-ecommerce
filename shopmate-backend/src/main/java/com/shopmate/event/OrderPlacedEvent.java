package com.shopmate.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderPlacedEvent(String eventId, Long orderId, Long userId, BigDecimal totalAmount, Instant occurredAt) implements DomainEvent {

    public static OrderPlacedEvent of(Long orderId, Long userId, BigDecimal totalAmount) {
        return new OrderPlacedEvent(UUID.randomUUID().toString(), orderId, userId, totalAmount, Instant.now());
    }

    @Override
    public String topic() {
        return Topics.ORDER_PLACED;
    }

    @Override
    public String key() {
        return String.valueOf(orderId);
    }
}
