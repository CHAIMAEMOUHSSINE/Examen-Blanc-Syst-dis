package net.chaimae.customerservice.commad.controllers;

import net.chaimae.customerservice.commad.commands.CreateCustomerCommand;
import net.chaimae.customerservice.commad.commands.UpdateCustomerCommand;
import net.chaimae.customerservice.dto.CustomerRequest;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/customers")
@RequiredArgsConstructor
public class CustomerCommandController {

    private final CommandGateway commandGateway;

    @PostMapping
    public CompletableFuture<String> createCustomer(
            @RequestBody CustomerRequest request) {

        return commandGateway.send(
                new CreateCustomerCommand(
                        UUID.randomUUID().toString(),
                        request.name(),
                        request.address(),
                        request.email(),
                        request.phone()
                )
        );
    }

    @PutMapping("/{id}")
    public CompletableFuture<String> updateCustomer(
            @PathVariable String id,
            @RequestBody CustomerRequest request) {

        return commandGateway.send(
                new UpdateCustomerCommand(
                        id,
                        request.name(),
                        request.address(),
                        request.email(),
                        request.phone()
                )
        ).thenApply(result -> id);
    }
}