package com.shopmate.event;

import java.time.Instant;
import java.util.UUID;

public record InventoryUpdatedEvent(String eventId, Long productId, int stockQuantity, Instant occurredAt) implements DomainEvent {

    public static InventoryUpdatedEvent of(Long productId, int stockQuantity) {
        return new InventoryUpdatedEvent(UUID.randomUUID().toString(), productId, stockQuantity, Instant.now());
    }

    @Override
    public String topic() {
        return Topics.INVENTORY_UPDATED;
    }

    @Override
    public String key() {
        return String.valueOf(productId);
    }
}
