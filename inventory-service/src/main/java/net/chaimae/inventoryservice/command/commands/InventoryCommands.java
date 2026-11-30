package net.chaimae.inventoryservice.command.commands;

import net.chaimae.inventoryservice.enums.ProductStatus;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.math.BigDecimal;

public class InventoryCommands {

    public record CreateCategoryCommand(
            @TargetAggregateIdentifier String id,
            String name,
            String description
    ) {}

    public record UpdateCategoryCommand(
            @TargetAggregateIdentifier String id,
            String name,
            String description
    ) {}

    public record CreateProductCommand(
            @TargetAggregateIdentifier String id,
            String name,
            BigDecimal price,
            int stock,
            ProductStatus status,
            String categoryId
    ) {}

    public record UpdateProductCommand(
            @TargetAggregateIdentifier String id,
            String name,
            BigDecimal price,
            int stock,
            ProductStatus status,
            String categoryId
    ) {}

    public record ReserveStockCommand(
            @TargetAggregateIdentifier String id,
            int quantity
    ) {}

    public record ReleaseStockCommand(
            @TargetAggregateIdentifier String id,
            int quantity
    ) {}
}