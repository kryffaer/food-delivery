package com.fooddelivery.paymentservice.domain;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record Refund(UUID orderId, BigDecimal amount, OffsetDateTime createdAt) {}
