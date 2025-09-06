package com.ordering_system.order_service.service;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ordering_system.order_service.domain.Order;
import com.ordering_system.order_service.domain.OutboxEvent;
import com.ordering_system.order_service.repo.OrderRepository;
import com.ordering_system.order_service.repo.OutboxRepository;

import jakarta.transaction.Transactional;

@Service
public class OrderService {
    private final OrderRepository orders;
    private final OutboxRepository outbox;
    private final ObjectMapper mapper;

    public OrderService(OrderRepository orders, OutboxRepository outbox, ObjectMapper mapper) {
        this.orders = orders;
        this.outbox = outbox;
        this.mapper = mapper;
    }

    public record CreateOrderRequest(String customerId, Long total) {}
    public record OrderCreatedPayload(String orderId, String customerId, Long total) {}

    @Transactional
    public Order create(CreateOrderRequest req) {
        // persist order
        Order o = new Order();
        o.setCustomerId(req.customerId());
        o.setTotal(req.total());
        orders.save(o);

        // persist outbox in same TX
        OutboxEvent evt = new OutboxEvent();
        evt.setAggregateType("ORDER");
        evt.setAggregateId(o.getId());
        evt.setType("order.created");
        evt.setPayload(toJson(new OrderCreatedPayload(o.getId(), o.getCustomerId(), o.getTotal())));
        outbox.save(evt);

        return o;
    }

    private String toJson(Object obj) {
        try{
            return mapper.writeValueAsString(obj);
        } catch(Exception e) {
            throw new RuntimeException("JSON serialization failed", e);
        }
    }

    public Order get(String id) {
        return orders.findById(id).orElseThrow(() -> new IllegalArgumentException("Order not found: "+id));
    }
}
