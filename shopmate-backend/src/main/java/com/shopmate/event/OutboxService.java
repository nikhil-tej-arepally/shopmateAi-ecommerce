package com.shopmate.event;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopmate.entity.OutboxEvent;
import com.shopmate.repository.OutboxEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OutboxService {

    private final OutboxEventRepository repository;
    private final ObjectMapper mapper;

    public OutboxService(OutboxEventRepository repository, ObjectMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    /** Must join the business transaction, so the event is stored only if the change commits. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void add(DomainEvent event) {
        try {
            OutboxEvent row = new OutboxEvent();
            row.setTopic(event.topic());
            row.setAggregateKey(event.key());
            row.setPayload(mapper.writeValueAsString(event));
            repository.save(row);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Cannot serialize event", ex);
        }
    }
}
