package net.chaimae.inventoryservice.command.aggregates;

import net.chaimae.inventoryservice.command.commands.InventoryCommands.*;
import net.chaimae.inventoryservice.events.InventoryEvents.*;
import net.chaimae.inventoryservice.enums.ProductStatus;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class ProductAggregate {

    @AggregateIdentifier
    private String id;

    private String name;
    private BigDecimal price;
    private int stock;
    private ProductStatus status;
    private String categoryId;

    public ProductAggregate() {
    }

    // CREATE PRODUCT

    @CommandHandler
    public ProductAggregate(CreateProductCommand command) {

        validate(command.name(), command.price(),
                command.stock(), command.categoryId());

        apply(new ProductCreatedEvent(
                command.id(),
                command.name(),
                command.price(),
                command.stock(),
                resolveStatus(command.stock(), command.status()),
                command.categoryId()
        ));
    }

    @EventSourcingHandler
    public void on(ProductCreatedEvent event) {
        this.id = event.id();
        this.name = event.name();
        this.price = event.price();
        this.stock = event.stock();
        this.status = event.status();
        this.categoryId = event.categoryId();
    }

    // UPDATE PRODUCT

    @CommandHandler
    public void handle(UpdateProductCommand command) {

        validate(command.name(), command.price(),
                command.stock(), command.categoryId());

        apply(new ProductUpdatedEvent(
                command.id(),
                command.name(),
                command.price(),
                command.stock(),
                resolveStatus(command.stock(), command.status()),
                command.categoryId()
        ));
    }

    @EventSourcingHandler
    public void on(ProductUpdatedEvent event) {
        this.name = event.name();
        this.price = event.price();
        this.stock = event.stock();
        this.status = event.status();
        this.categoryId = event.categoryId();
    }

    // RESERVE STOCK

    @CommandHandler
    public void handle(ReserveStockCommand command) {

        if (command.quantity() <= 0) {
            throw new IllegalArgumentException("Invalid quantity");
        }

        if (status != ProductStatus.AVAILABLE) {
            throw new IllegalStateException("Product is not available");
        }

        if (stock < command.quantity()) {
            throw new IllegalStateException("Insufficient stock");
        }

        int newStock = stock - command.quantity();

        apply(new StockReservedEvent(
                id,
                newStock,
                resolveStatus(newStock, status)
        ));
    }

    @EventSourcingHandler
    public void on(StockReservedEvent event) {
        this.stock = event.stock();
        this.status = event.status();
    }

    // RELEASE STOCK

    @CommandHandler
    public void handle(ReleaseStockCommand command) {

        if (command.quantity() <= 0) {
            throw new IllegalArgumentException("Invalid quantity");
        }

        int newStock = Math.addExact(stock, command.quantity());

        apply(new StockReleasedEvent(
                id,
                newStock,
                resolveStatus(newStock, status)
        ));
    }

    @EventSourcingHandler
    public void on(StockReleasedEvent event) {
        this.stock = event.stock();
        this.status = event.status();
    }

    // VALIDATION

    private void validate(String name, BigDecimal price,
                          int stock, String categoryId) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name is required");
        }

        if (price == null || price.signum() <= 0) {
            throw new IllegalArgumentException("Invalid price");
        }

        if (stock < 0) {
            throw new IllegalArgumentException("Invalid stock");
        }

        if (categoryId == null || categoryId.isBlank()) {
            throw new IllegalArgumentException("Category is required");
        }
    }

    private ProductStatus resolveStatus(int stock, ProductStatus status) {

        if (status == ProductStatus.PRODUCTION
                || status == ProductStatus.DISCONTINUED) {
            return status;
        }

        return stock == 0
                ? ProductStatus.OUT_OF_STOCK
                : ProductStatus.AVAILABLE;
    }
}