package net.chaimae.inventoryservice.command.controllers;


import net.chaimae.inventoryservice.command.commands.InventoryCommands.*;
import net.chaimae.inventoryservice.dto.*;
import net.chaimae.inventoryservice.query.entities.Category;
import net.chaimae.inventoryservice.query.queries.InventoryQueries.GetCategoryByIdQuery;

import lombok.RequiredArgsConstructor;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;

import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequiredArgsConstructor
public class InventoryCommandController {

    private final CommandGateway commandGateway;
    private final QueryGateway queryGateway;

    // CREATE CATEGORY

    @PostMapping("/categories")
    public CompletableFuture<String> createCategory(
            @RequestBody CategoryRequest request) {

        String id = UUID.randomUUID().toString();

        return commandGateway.send(
                new CreateCategoryCommand(
                        id,
                        request.name(),
                        request.description()
                )
        ).thenApply(result -> id);
    }

    // UPDATE CATEGORY

    @PutMapping("/categories/{id}")
    public CompletableFuture<String> updateCategory(
            @PathVariable String id,
            @RequestBody CategoryRequest request) {

        return commandGateway.send(
                new UpdateCategoryCommand(
                        id,
                        request.name(),
                        request.description()
                )
        ).thenApply(result -> id);
    }

    // CREATE PRODUCT

    @PostMapping("/products")
    public CompletableFuture<String> createProduct(
            @RequestBody ProductRequest request) {

        String id = UUID.randomUUID().toString();

        return queryGateway.query(
                new GetCategoryByIdQuery(request.categoryId()),
                ResponseTypes.instanceOf(Category.class)
        ).thenCompose(category -> commandGateway.send(
                new CreateProductCommand(
                        id,
                        request.name(),
                        request.price(),
                        request.stock(),
                        request.status(),
                        request.categoryId()
                )
        )).thenApply(result -> id);
    }

    // UPDATE PRODUCT

    @PutMapping("/products/{id}")
    public CompletableFuture<String> updateProduct(
            @PathVariable String id,
            @RequestBody ProductRequest request) {

        return queryGateway.query(
                new GetCategoryByIdQuery(request.categoryId()),
                ResponseTypes.instanceOf(Category.class)
        ).thenCompose(category -> commandGateway.send(
                new UpdateProductCommand(
                        id,
                        request.name(),
                        request.price(),
                        request.stock(),
                        request.status(),
                        request.categoryId()
                )
        )).thenApply(result -> id);
    }

    // RESERVE STOCK

    @PutMapping("/products/{id}/reserve")
    public CompletableFuture<String> reserveStock(
            @PathVariable String id,
            @RequestParam int quantity) {

        return commandGateway.send(
                new ReserveStockCommand(id, quantity)
        ).thenApply(result -> id);
    }

    // RELEASE STOCK

    @PutMapping("/products/{id}/release")
    public CompletableFuture<String> releaseStock(
            @PathVariable String id,
            @RequestParam int quantity) {

        return commandGateway.send(
                new ReleaseStockCommand(id, quantity)
        ).thenApply(result -> id);
    }
}