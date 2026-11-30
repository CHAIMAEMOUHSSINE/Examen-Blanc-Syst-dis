package net.chaimae.inventoryservice.query.handlers;

import net.chaimae.inventoryservice.events.InventoryEvents.*;
import net.chaimae.inventoryservice.query.entities.*;
import net.chaimae.inventoryservice.query.repositories.*;
import net.chaimae.inventoryservice.query.queries.*;

import lombok.RequiredArgsConstructor;

import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

import static net.chaimae.inventoryservice.query.queries.InventoryQueries.*;

@Component
@RequiredArgsConstructor
@ProcessingGroup("inventory-projection")
public class InventoryProjection {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    // CATEGORY EVENTS

    @EventHandler
    public void on(CategoryCreatedEvent event) {

        Category category = Category.builder()
                .id(event.id())
                .name(event.name())
                .description(event.description())
                .build();

        categoryRepository.save(category);
    }

    @EventHandler
    public void on(CategoryUpdatedEvent event) {

        Category category = categoryRepository
                .findById(event.id())
                .orElseThrow();

        category.setName(event.name());
        category.setDescription(event.description());

        categoryRepository.save(category);
    }

    // PRODUCT EVENTS

    @EventHandler
    public void on(ProductCreatedEvent event) {

        Category category = categoryRepository
                .findById(event.categoryId())
                .orElseThrow();

        Product product = Product.builder()
                .id(event.id())
                .name(event.name())
                .price(event.price())
                .stock(event.stock())
                .status(event.status())
                .category(category)
                .build();

        productRepository.save(product);
    }

    @EventHandler
    public void on(ProductUpdatedEvent event) {

        Product product = productRepository
                .findById(event.id())
                .orElseThrow();

        Category category = categoryRepository
                .findById(event.categoryId())
                .orElseThrow();

        product.setName(event.name());
        product.setPrice(event.price());
        product.setStock(event.stock());
        product.setStatus(event.status());
        product.setCategory(category);

        productRepository.save(product);
    }

    @EventHandler
    public void on(StockReservedEvent event) {

        Product product = productRepository
                .findById(event.id())
                .orElseThrow();

        product.setStock(event.stock());
        product.setStatus(event.status());

        productRepository.save(product);
    }

    @EventHandler
    public void on(StockReleasedEvent event) {

        Product product = productRepository
                .findById(event.id())
                .orElseThrow();

        product.setStock(event.stock());
        product.setStatus(event.status());

        productRepository.save(product);
    }

    // CATEGORY QUERIES

    @QueryHandler
    public List<Category> handle(GetAllCategoriesQuery query) {
        return categoryRepository.findAll();
    }

    @QueryHandler
    public Category handle(GetCategoryByIdQuery query) {
        return categoryRepository.findById(query.id())
                .orElseThrow();
    }

    // PRODUCT QUERIES

    @QueryHandler
    public List<Product> handle(GetAllProductsQuery query) {
        return productRepository.findAll();
    }

    @QueryHandler
    public Product handle(GetProductByIdQuery query) {
        return productRepository.findById(query.id())
                .orElseThrow();
    }

    @QueryHandler
    public List<Product> handle(GetProductsByCategoryQuery query) {
        return productRepository.findByCategory_Id(
                query.categoryId()
        );
    }
}