package com.shopmate.event;

import java.time.Instant;
import java.util.UUID;

public record ProductCreatedEvent(String eventId, Long productId, String name, Instant occurredAt) implements DomainEvent {

    public static ProductCreatedEvent of(Long productId, String name) {
        return new ProductCreatedEvent(UUID.randomUUID().toString(), productId, name, Instant.now());
    }

    @Override
    public String topic() {
        return Topics.PRODUCT_CREATED;
    }

    @Override
    public String key() {
        return String.valueOf(productId);
    }
}
