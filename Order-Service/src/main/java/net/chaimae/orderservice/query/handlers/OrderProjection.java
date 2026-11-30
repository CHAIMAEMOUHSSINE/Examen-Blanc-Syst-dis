package net.chaimae.orderservice.query.handlers;

import net.chaimae.orderservice.events.OrderEvents.*;
import net.chaimae.orderservice.enums.OrderStatus;
import net.chaimae.orderservice.query.entities.*;
import net.chaimae.orderservice.query.repositories.OrderRepository;
import net.chaimae.orderservice.query.queries.OrderQueries.*;

import lombok.RequiredArgsConstructor;

import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@ProcessingGroup("order-projection")
public class OrderProjection {

    private final OrderRepository orderRepository;

    // CREATE ORDER PROJECTION

    @EventHandler
    public void on(OrderCreatedEvent event) {

        Order order = Order.builder()
                .id(event.id())
                .customerId(event.customerId())
                .orderDate(event.orderDate())
                .deliveryDate(event.deliveryDate())
                .deliveryAddress(event.deliveryAddress())
                .status(OrderStatus.CREATED)
                .build();

        for (OrderLineData line : event.orderLines()) {

            OrderLine orderLine = OrderLine.builder()
                    .id(line.id())
                    .productId(line.productId())
                    .quantity(line.quantity())
                    .unitPrice(line.unitPrice())
                    .discount(line.discount())
                    .order(order)
                    .build();

            order.getOrderLines().add(orderLine);
        }

        orderRepository.save(order);
    }

    // UPDATE STATUS PROJECTION

    @EventHandler
    public void on(OrderStatusChangedEvent event) {

        Order order = orderRepository
                .findById(event.id())
                .orElseThrow();

        order.setStatus(event.status());

        orderRepository.save(order);
    }

    // QUERIES

    @QueryHandler
    public List<Order> handle(GetAllOrdersQuery query) {

        return orderRepository.findAll();
    }

    @QueryHandler
    public Order handle(GetOrderByIdQuery query) {

        return orderRepository.findById(query.id())
                .orElseThrow();
    }

    @QueryHandler
    public List<Order> handle(GetOrdersByCustomerQuery query) {

        return orderRepository.findByCustomerId(
                query.customerId()
        );
    }
}