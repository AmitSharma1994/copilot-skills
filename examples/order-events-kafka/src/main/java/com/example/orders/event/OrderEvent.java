package com.example.orders.event;

import java.math.BigDecimal;

/**
 * Domain event published to the {@code orders} topic. {@code orderId} is used as the
 * Kafka partition key so all events for one order keep per-key ordering.
 */
public record OrderEvent(String orderId, String status, BigDecimal amount) {
}
