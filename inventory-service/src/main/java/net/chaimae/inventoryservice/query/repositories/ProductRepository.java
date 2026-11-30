package net.chaimae.inventoryservice.query.repositories;

import net.chaimae.inventoryservice.query.entities.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository
        extends JpaRepository<Product, String> {

    List<Product> findByCategory_Id(String categoryId);
}