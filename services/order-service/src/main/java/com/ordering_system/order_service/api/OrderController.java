package com.ordering_system.order_service.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ordering_system.order_service.domain.Order;
import com.ordering_system.order_service.service.OrderService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService svc;
    public OrderController(OrderService svc) {
        this.svc = svc;
    }

    public record CreatedOrderDto(@NotBlank String customerId, @Min(1) Long total) {}

    @PostMapping
    public ResponseEntity<Order> create(@RequestBody @Valid CreatedOrderDto dto) {
        Order o = svc.create(new OrderService.CreateOrderRequest(dto.customerId(), dto.total()));
        return ResponseEntity.ok(o);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> get(@PathVariable String id) {
        return ResponseEntity.ok(svc.get(id));
    }
}
