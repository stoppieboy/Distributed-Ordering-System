package com.ordering_system.order_service.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ordering_system.order_service.domain.OutboxEvent;

public interface OutboxRepository extends JpaRepository<OutboxEvent, String> {
    List<OutboxEvent> findTop100ByPublishedFalseOrderByCreatedAtAsc();
}
