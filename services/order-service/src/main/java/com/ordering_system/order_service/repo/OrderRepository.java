package com.ordering_system.order_service.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ordering_system.order_service.domain.Order;

public interface OrderRepository extends JpaRepository<Order, String> {}
