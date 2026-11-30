package net.chaimae.orderservice.command.commands;

import net.chaimae.orderservice.dto.OrderLineRequest;
import net.chaimae.orderservice.enums.OrderStatus;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.time.LocalDate;
import java.util.List;

public class OrderCommands {

    public record CreateOrderCommand(
            @TargetAggregateIdentifier String id,
            String customerId,
            LocalDate orderDate,
            LocalDate deliveryDate,
            String deliveryAddress,
            List<OrderLineRequest> orderLines
    ) {}

    public record ChangeOrderStatusCommand(
            @TargetAggregateIdentifier String id,
            OrderStatus status
    ) {}
}