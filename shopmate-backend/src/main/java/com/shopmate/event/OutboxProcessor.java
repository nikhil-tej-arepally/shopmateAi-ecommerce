
package com.shopmate.event;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopmate.entity.OutboxEvent;
import com.shopmate.repository.OutboxEventRepository;
import com.shopmate.repository.SalesStatRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Component
public class OutboxProcessor {

    private static final Logger log =
            LoggerFactory.getLogger(OutboxProcessor.class);

    // Use one consistent timezone for daily sales statistics.
    private static final ZoneId SALES_TIMEZONE =
            ZoneId.of("Asia/Kolkata");

    private final OutboxEventRepository outboxRepository;
    private final SalesStatRepository salesStatRepository;
    private final ObjectMapper mapper;

    public OutboxProcessor(
            OutboxEventRepository outboxRepository,
            SalesStatRepository salesStatRepository,
            ObjectMapper mapper) {

        this.outboxRepository = outboxRepository;
        this.salesStatRepository = salesStatRepository;
        this.mapper = mapper;
    }


@Scheduled(fixedDelayString = "${app.outbox.delay-ms:5000}")
@Transactional
public void processPendingEvents() {

    log.info("OUTBOX: Scheduler started");

    List<OutboxEvent> events =
            outboxRepository.findTop50ByTopicInAndPublishedAtIsNullOrderByIdAsc(
                    List.of(
                            Topics.ORDER_PLACED,
                            Topics.ORDER_CANCELLED,
                            Topics.PAYMENT_COMPLETED
                    )
            );

    log.info("OUTBOX: Found {} pending sales events", events.size());

    for (OutboxEvent event : events) {
        try {
            log.info("OUTBOX: Processing id={}, topic={}, payload={}",
                    event.getId(), event.getTopic(), event.getPayload());

            processEvent(event);

            event.setPublishedAt(Instant.now());
            outboxRepository.save(event);

            log.info("OUTBOX: Successfully processed event {}", event.getId());

        } catch (Exception ex) {
            log.error("OUTBOX: Failed processing event {}", event.getId(), ex);
            throw ex;
        }
    }
}


    private void processEvent(OutboxEvent event) {

        try {
            JsonNode payload = mapper.readTree(event.getPayload());

            Instant occurredAt =
                    Instant.parse(payload.path("occurredAt").asText());

            LocalDate day =
                    occurredAt.atZone(SALES_TIMEZONE).toLocalDate();

            switch (event.getTopic()) {

                case Topics.ORDER_PLACED -> {

                    BigDecimal amount =
                            new BigDecimal(
                                    payload.path("totalAmount").asText());

                    salesStatRepository.add(
                            day,
                            1,
                            0,
                            amount,
                            BigDecimal.ZERO,
                            BigDecimal.ZERO
                    );
                }

                case Topics.ORDER_CANCELLED -> {

                    BigDecimal amount =
                            new BigDecimal(
                                    payload.path("totalAmount").asText());

                    salesStatRepository.add(
                            day,
                            0,
                            1,
                            BigDecimal.ZERO,
                            amount,
                            BigDecimal.ZERO
                    );
                }

                case Topics.PAYMENT_COMPLETED -> {

                    BigDecimal amount =
                            new BigDecimal(
                                    payload.path("amount").asText());

                    salesStatRepository.add(
                            day,
                            0,
                            0,
                            BigDecimal.ZERO,
                            BigDecimal.ZERO,
                            amount
                    );
                }

                default -> throw new IllegalArgumentException(
                        "Unsupported outbox topic: " + event.getTopic());
            }

        } catch (Exception ex) {
            throw new IllegalStateException(
                    "Failed to process outbox event " + event.getId(), ex);
        }
    }
}
