package com.shopmate.repository;

import com.shopmate.entity.*;
import org.springframework.data.jpa.repository.*;


public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent, Long> {
    boolean existsByConsumerAndEventId(String consumer, String eventId);
}
