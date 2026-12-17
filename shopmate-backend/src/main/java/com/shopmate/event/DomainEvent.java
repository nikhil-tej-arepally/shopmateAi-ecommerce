package com.shopmate.event;


public interface DomainEvent {
    String eventId();
    String topic();
    String key();
}
