package net.chaimae.inventoryservice.query.controllers;


import net.chaimae.inventoryservice.query.entities.*;
import net.chaimae.inventoryservice.query.queries.InventoryQueries.*;

import lombok.RequiredArgsConstructor;

import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequiredArgsConstructor
public class InventoryQueryController {

    private final QueryGateway queryGateway;

    @GetMapping("/categories")
    public CompletableFuture<List<Category>> getAllCategories() {

        return queryGateway.query(
                new GetAllCategoriesQuery(),
                ResponseTypes.multipleInstancesOf(Category.class)
        );
    }

    @GetMapping("/categories/{id}")
    public CompletableFuture<Category> getCategoryById(
            @PathVariable String id) {

        return queryGateway.query(
                new GetCategoryByIdQuery(id),
                ResponseTypes.instanceOf(Category.class)
        );
    }

    @GetMapping("/products")
    public CompletableFuture<List<Product>> getAllProducts() {

        return queryGateway.query(
                new GetAllProductsQuery(),
                ResponseTypes.multipleInstancesOf(Product.class)
        );
    }

    @GetMapping("/products/{id}")
    public CompletableFuture<Product> getProductById(
            @PathVariable String id) {

        return queryGateway.query(
                new GetProductByIdQuery(id),
                ResponseTypes.instanceOf(Product.class)
        );
    }

    @GetMapping("/categories/{id}/products")
    public CompletableFuture<List<Product>> getProductsByCategory(
            @PathVariable String id) {

        return queryGateway.query(
                new GetProductsByCategoryQuery(id),
                ResponseTypes.multipleInstancesOf(Product.class)
        );
    }
}
