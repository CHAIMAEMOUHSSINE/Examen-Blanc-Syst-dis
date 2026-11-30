package net.chaimae.orderservice.dto;

import java.math.BigDecimal;

public record OrderLineRequest(
        String productId,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal discount
) {}