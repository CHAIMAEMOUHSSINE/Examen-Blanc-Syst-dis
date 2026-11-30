package net.chaimae.inventoryservice.query.queries;

public class InventoryQueries {

    public record GetAllCategoriesQuery() {}

    public record GetCategoryByIdQuery(String id) {}

    public record GetAllProductsQuery() {}

    public record GetProductByIdQuery(String id) {}

    public record GetProductsByCategoryQuery(
            String categoryId
    ) {}
}