package net.chaimae.orderservice.query.queries;

public class OrderQueries {

    public record GetAllOrdersQuery() {}

    public record GetOrderByIdQuery(String id) {}

    public record GetOrdersByCustomerQuery(
            String customerId
    ) {}
}