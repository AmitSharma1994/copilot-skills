package com.example.orders.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.orders.event.OrderEvent;
import com.example.orders.messaging.OrderProducer;
import com.example.orders.service.OrderService;

/**
 * Thin HTTP edge: POST publishes an order event to Kafka (async), GET reads the
 * processed result from the store.
 */
@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderProducer producer;
    private final OrderService orderService;

    public OrderController(OrderProducer producer, OrderService orderService) {
        this.producer = producer;
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void publish(@RequestBody OrderEvent event) {
        producer.send(event);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderEvent> get(@PathVariable String orderId) {
        return orderService.findById(orderId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
