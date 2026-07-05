package com.example.orders.service;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.example.orders.event.OrderEvent;
import com.example.orders.exception.ValidationException;

/**
 * Processes order events idempotently into an in-memory store (stands in for a
 * database). Validation failures raise non-retryable exceptions that the consumer's
 * error handler routes to the DLQ.
 */
@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private static final Set<String> ALLOWED_STATUSES =
            Set.of("CREATED", "PAID", "SHIPPED", "CANCELLED");

    private final ConcurrentHashMap<String, OrderEvent> store = new ConcurrentHashMap<>();

    /**
     * Validate then upsert. Upsert-by-key makes redelivery a no-op, satisfying the
     * at-least-once idempotency requirement.
     */
    public void process(OrderEvent event) {
        validate(event);
        store.put(event.orderId(), event); // idempotent: replays overwrite with same data
        log.info("Stored order {} with status {}", event.orderId(), event.status());
    }

    public Optional<OrderEvent> findById(String orderId) {
        return Optional.ofNullable(store.get(orderId));
    }

    private void validate(OrderEvent event) {
        if (event.orderId() == null || event.orderId().isBlank()) {
            throw new ValidationException("orderId is required");
        }
        if (event.status() == null || !ALLOWED_STATUSES.contains(event.status())) {
            throw new ValidationException("Unknown status: " + (event == null ? null : event.status()));
        }
        if (event.amount() == null || event.amount().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("amount must be >= 0");
        }
    }
}
