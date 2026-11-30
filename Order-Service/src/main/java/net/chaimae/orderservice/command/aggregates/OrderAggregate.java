package net.chaimae.orderservice.command.aggregates;

import net.chaimae.orderservice.command.commands.OrderCommands.*;
import net.chaimae.orderservice.events.OrderEvents.*;
import net.chaimae.orderservice.enums.OrderStatus;
import net.chaimae.orderservice.dto.OrderLineRequest;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class OrderAggregate {

    @AggregateIdentifier
    private String id;

    private String customerId;
    private LocalDate orderDate;
    private LocalDate deliveryDate;
    private String deliveryAddress;
    private OrderStatus status;
    private List<OrderLineData> orderLines;

    public OrderAggregate() {
    }

    // CREATE ORDER

    @CommandHandler
    public OrderAggregate(CreateOrderCommand command) {

        if (command.customerId() == null
                || command.customerId().isBlank()) {
            throw new IllegalArgumentException("Customer is required");
        }

        if (command.deliveryAddress() == null
                || command.deliveryAddress().isBlank()) {
            throw new IllegalArgumentException("Address is required");
        }

        if (command.deliveryDate() == null
                || command.deliveryDate().isBefore(command.orderDate())) {
            throw new IllegalArgumentException("Invalid delivery date");
        }

        if (command.orderLines() == null
                || command.orderLines().isEmpty()) {
            throw new IllegalArgumentException("Order must contain products");
        }

        for (OrderLineRequest line : command.orderLines()) {
            validateOrderLine(line);
        }

        List<OrderLineData> lines = command.orderLines()
                .stream()
                .map(line -> new OrderLineData(
                        UUID.randomUUID().toString(),
                        line.productId(),
                        line.quantity(),
                        line.unitPrice(),
                        line.discount()
                ))
                .toList();

        apply(new OrderCreatedEvent(
                command.id(),
                command.customerId(),
                command.orderDate(),
                command.deliveryDate(),
                command.deliveryAddress(),
                lines
        ));
    }

    @EventSourcingHandler
    public void on(OrderCreatedEvent event) {

        this.id = event.id();
        this.customerId = event.customerId();
        this.orderDate = event.orderDate();
        this.deliveryDate = event.deliveryDate();
        this.deliveryAddress = event.deliveryAddress();
        this.orderLines = event.orderLines();
        this.status = OrderStatus.CREATED;
    }

    // CHANGE STATUS

    @CommandHandler
    public void handle(ChangeOrderStatusCommand command) {

        if (!isValidTransition(command.status())) {
            throw new IllegalStateException(
                    "Invalid transition from "
                            + status + " to " + command.status()
            );
        }

        apply(new OrderStatusChangedEvent(
                id,
                command.status()
        ));
    }

    @EventSourcingHandler
    public void on(OrderStatusChangedEvent event) {
        this.status = event.status();
    }

    // VALIDATE STATUS

    private boolean isValidTransition(OrderStatus next) {

        return switch (status) {

            case CREATED ->
                    next == OrderStatus.ACTIVATED
                            || next == OrderStatus.ABANDONED;

            case ACTIVATED ->
                    next == OrderStatus.PREPARING
                            || next == OrderStatus.ABANDONED;

            case PREPARING ->
                    next == OrderStatus.SHIPPED;

            case SHIPPED ->
                    next == OrderStatus.DELIVERED;

            case DELIVERED, ABANDONED -> false;
        };
    }

    // VALIDATE ORDER LINE

    private void validateOrderLine(OrderLineRequest line) {

        if (line == null) {
            throw new IllegalArgumentException("Invalid order line");
        }

        if (line.productId() == null
                || line.productId().isBlank()) {
            throw new IllegalArgumentException("Product is required");
        }

        if (line.quantity() <= 0) {
            throw new IllegalArgumentException("Invalid quantity");
        }

        if (line.unitPrice() == null
                || line.unitPrice().signum() <= 0) {
            throw new IllegalArgumentException("Invalid price");
        }

        if (line.discount() == null
                || line.discount().signum() < 0
                || line.discount().compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("Invalid discount");
        }
    }
}