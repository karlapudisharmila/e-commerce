package com.ecom.orderservice.controller;

import com.ecom.orderservice.dto.OrderCreateRequest;
import com.ecom.orderservice.dto.OrderSummaryResponse;
import com.ecom.orderservice.entity.Order;
import com.ecom.orderservice.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Order> place(@RequestHeader("X-Customer-Email") String customerEmail,
                                       @Validated @RequestBody OrderCreateRequest req) {
        return ResponseEntity.ok(service.placeOrder(customerEmail, req));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> get(@PathVariable Long id) {
        return ResponseEntity.ok(service.getOrder(id));
    }

    @GetMapping("/{id}/summary")
    public ResponseEntity<OrderSummaryResponse> summary(@PathVariable Long id) {
        return ResponseEntity.ok(service.summary(id));
    }
}

