package net.chaimae.orderservice.query.controllers;

import net.chaimae.orderservice.query.entities.Order;
import net.chaimae.orderservice.query.queries.OrderQueries.*;

import lombok.RequiredArgsConstructor;

import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderQueryController {

    private final QueryGateway queryGateway;

    @GetMapping
    public CompletableFuture<List<Order>> getAllOrders() {

        return queryGateway.query(
                new GetAllOrdersQuery(),
                ResponseTypes.multipleInstancesOf(Order.class)
        );
    }

    @GetMapping("/{id}")
    public CompletableFuture<Order> getOrderById(
            @PathVariable String id) {

        return queryGateway.query(
                new GetOrderByIdQuery(id),
                ResponseTypes.instanceOf(Order.class)
        );
    }

    @GetMapping("/customer/{customerId}")
    public CompletableFuture<List<Order>> getOrdersByCustomer(
            @PathVariable String customerId) {

        return queryGateway.query(
                new GetOrdersByCustomerQuery(customerId),
                ResponseTypes.multipleInstancesOf(Order.class)
        );
    }
}