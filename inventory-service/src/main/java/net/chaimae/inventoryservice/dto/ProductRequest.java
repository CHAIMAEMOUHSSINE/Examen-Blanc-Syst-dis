package net.chaimae.inventoryservice.dto;

import net.chaimae.inventoryservice.enums.ProductStatus;
import java.math.BigDecimal;

public record ProductRequest(
        String name,
        BigDecimal price,
        int stock,
        ProductStatus status,
        String categoryId
) {}