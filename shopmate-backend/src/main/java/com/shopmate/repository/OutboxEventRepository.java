
package com.shopmate.repository;

import com.shopmate.entity.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import jakarta.persistence.LockModeType;
import java.util.List;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	List<OutboxEvent> findTop50ByTopicInAndPublishedAtIsNullOrderByIdAsc(
	        List<String> topics);
}
