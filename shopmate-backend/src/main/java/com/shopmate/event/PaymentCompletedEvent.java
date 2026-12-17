package com.shopmate.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentCompletedEvent(String eventId, Long orderId, Long userId, BigDecimal amount, Instant occurredAt) implements DomainEvent {

    public static PaymentCompletedEvent of(Long orderId, Long userId, BigDecimal amount) {
        return new PaymentCompletedEvent(UUID.randomUUID().toString(), orderId, userId, amount, Instant.now());
    }

    @Override
    public String topic() {
        return Topics.PAYMENT_COMPLETED;
    }

    @Override
    public String key() {
        return String.valueOf(orderId);
    }
}
