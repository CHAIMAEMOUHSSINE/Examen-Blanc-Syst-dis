package net.chaimae.orderservice.dto;

import java.time.LocalDate;
import java.util.List;

public record OrderRequest(
        String customerId,
        LocalDate deliveryDate,
        String deliveryAddress,
        List<OrderLineRequest> orderLines
) {}