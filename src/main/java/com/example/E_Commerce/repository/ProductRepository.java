package com.example.E_Commerce.repository;

import com.example.E_Commerce.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    Optional<Product> findBySku(String sku);
    
    List<Product> findByCategory(String category);
    
    boolean existsBySku(String sku);
    
    // Search products by name (case-insensitive, partial match)
    List<Product> findByNameContainingIgnoreCase(String name);
    
    // Find products by price range
    List<Product> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);
    
    // Find products in stock (quantity > 0)
    List<Product> findByQuantityGreaterThan(Integer quantity);
    
    // Find products out of stock (quantity = 0)
    List<Product> findByQuantity(Integer quantity);
    
    // Find products by category and price range
    List<Product> findByCategoryAndPriceBetween(String category, BigDecimal minPrice, BigDecimal maxPrice);
    
    // Find products by name containing and category
    List<Product> findByNameContainingIgnoreCaseAndCategory(String name, String category);
}
