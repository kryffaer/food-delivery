package com.fooddelivery.orderservice.domain.model;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.List;

public class Order {
    private UUID id;
    private UUID customerId;
    private UUID restaurantId;
    private BigDecimal totalAmount;
    private final List<OrderLine> lines;
    private String status; // PENDING_PAYMENT, PAID, CANCELLED

    public Order(UUID customerId, UUID restaurantId, BigDecimal totalAmount, List<OrderLine> lines) {
        validateLines(lines);
        if (totalAmount == null || totalAmount.signum() <= 0
                || totalAmount.compareTo(new BigDecimal("9999999999999999.99")) > 0
                || totalAmount.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Invalid order total");
        }
        this.id = UUID.randomUUID();
        this.customerId = customerId;
        this.restaurantId = restaurantId;
        this.totalAmount = totalAmount;
        this.lines = List.copyOf(lines);
        this.status = "PENDING_PAYMENT";
    }

    public Order(UUID id, UUID customerId, UUID restaurantId, BigDecimal totalAmount, String status, List<OrderLine> lines) {
        this.id = id;
        this.customerId = customerId;
        this.restaurantId = restaurantId;
        this.totalAmount = totalAmount;
        this.lines = List.copyOf(lines);
        this.status = status;
    }

    public static void validateLines(List<OrderLine> lines) {
        if (lines == null || lines.isEmpty() || lines.size() > 50
                || lines.stream().map(OrderLine::itemId).distinct().count() != lines.size()) {
            throw new IllegalArgumentException("Expected 1 to 50 unique order lines");
        }
    }

    public List<OrderLine> getLines() { return lines; }
    public UUID getId() { return id; }
    public UUID getCustomerId() { return customerId; }
    public UUID getRestaurantId() { return restaurantId; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getStatus() { return status; }

    public boolean recordPaymentDecision(boolean approved) {
        if (!"PENDING_PAYMENT".equals(status)) {
            return false;
        }
        status = approved ? "PAID" : "CANCELLED";
        return true;
    }
}