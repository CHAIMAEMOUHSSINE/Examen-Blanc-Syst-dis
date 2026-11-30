package net.chaimae.orderservice.events;

import net.chaimae.orderservice.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class OrderEvents {

    public record OrderLineData(
            String id,
            String productId,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal discount
    ) {}

    public record OrderCreatedEvent(
            String id,
            String customerId,
            LocalDate orderDate,
            LocalDate deliveryDate,
            String deliveryAddress,
            List<OrderLineData> orderLines
    ) {}

    public record OrderStatusChangedEvent(
            String id,
            OrderStatus status
    ) {}
}