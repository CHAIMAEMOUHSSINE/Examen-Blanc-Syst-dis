package net.chaimae.orderservice.command.controllers;

import net.chaimae.orderservice.command.commands.OrderCommands.*;
import net.chaimae.orderservice.dto.OrderRequest;
import net.chaimae.orderservice.enums.OrderStatus;

import lombok.RequiredArgsConstructor;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderCommandController {

    private final CommandGateway commandGateway;

    // CREATE ORDER

    @PostMapping
    public CompletableFuture<String> createOrder(
            @RequestBody OrderRequest request) {

        String id = UUID.randomUUID().toString();

        return commandGateway.send(
                new CreateOrderCommand(
                        id,
                        request.customerId(),
                        LocalDate.now(),
                        request.deliveryDate(),
                        request.deliveryAddress(),
                        request.orderLines()
                )
        ).thenApply(result -> id);
    }

    // CHANGE STATUS

    @PutMapping("/{id}/status")
    public CompletableFuture<String> changeStatus(
            @PathVariable String id,
            @RequestParam OrderStatus status) {

        return commandGateway.send(
                new ChangeOrderStatusCommand(id, status)
        ).thenApply(result -> id);
    }
}