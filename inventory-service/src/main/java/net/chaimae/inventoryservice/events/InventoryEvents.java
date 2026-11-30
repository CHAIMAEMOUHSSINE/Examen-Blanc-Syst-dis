package net.chaimae.inventoryservice.events;

import net.chaimae.inventoryservice.enums.ProductStatus;

import java.math.BigDecimal;

public class InventoryEvents {

    public record CategoryCreatedEvent(
            String id,
            String name,
            String description
    ) {}

    public record CategoryUpdatedEvent(
            String id,
            String name,
            String description
    ) {}

    public record ProductCreatedEvent(
            String id,
            String name,
            BigDecimal price,
            int stock,
            ProductStatus status,
            String categoryId
    ) {}

    public record ProductUpdatedEvent(
            String id,
            String name,
            BigDecimal price,
            int stock,
            ProductStatus status,
            String categoryId
    ) {}

    public record StockReservedEvent(
            String id,
            int stock,
            ProductStatus status
    ) {}

    public record StockReleasedEvent(
            String id,
            int stock,
            ProductStatus status
    ) {}
}