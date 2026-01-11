package com.example.E_Commerce.service;

import com.example.E_Commerce.entity.Product;
import com.example.E_Commerce.exception.ProductNotFoundException;
import com.example.E_Commerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

    private final ProductRepository productRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    public Product getProductBySku(String sku) {
        return productRepository.findBySku(sku)
                .orElseThrow(() -> new ProductNotFoundException("Product with SKU " + sku + " not found"));
    }

    public List<Product> searchProductsByName(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }

    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategory(category);
    }

    public List<Product> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return productRepository.findByPriceBetween(minPrice, maxPrice);
    }

    public List<Product> getInStockProducts() {
        return productRepository.findByQuantityGreaterThan(0);
    }

    public List<Product> getOutOfStockProducts() {
        return productRepository.findByQuantity(0);
    }

    public List<Product> searchProducts(String name, String category, BigDecimal minPrice, BigDecimal maxPrice) {
        // If both name and category are provided
        if (name != null && !name.isEmpty() && category != null && !category.isEmpty()) {
            if (minPrice != null && maxPrice != null) {
                // Filter by all criteria
                List<Product> products = productRepository.findByNameContainingIgnoreCaseAndCategory(name, category);
                return products.stream()
                        .filter(p -> p.getPrice().compareTo(minPrice) >= 0 && p.getPrice().compareTo(maxPrice) <= 0)
                        .toList();
            }
            return productRepository.findByNameContainingIgnoreCaseAndCategory(name, category);
        }
        
        // If only name is provided
        if (name != null && !name.isEmpty()) {
            List<Product> products = productRepository.findByNameContainingIgnoreCase(name);
            if (minPrice != null && maxPrice != null) {
                return products.stream()
                        .filter(p -> p.getPrice().compareTo(minPrice) >= 0 && p.getPrice().compareTo(maxPrice) <= 0)
                        .toList();
            }
            return products;
        }
        
        // If only category is provided
        if (category != null && !category.isEmpty()) {
            if (minPrice != null && maxPrice != null) {
                return productRepository.findByCategoryAndPriceBetween(category, minPrice, maxPrice);
            }
            return productRepository.findByCategory(category);
        }
        
        // If only price range is provided
        if (minPrice != null && maxPrice != null) {
            return productRepository.findByPriceBetween(minPrice, maxPrice);
        }
        
        // If no filters, return all
        return productRepository.findAll();
    }

    public Product updateProductQuantity(Long id, Integer quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        product.setQuantity(quantity);
        return productRepository.save(product);
    }

    public Product createProduct(Product product) {
        // Check if SKU already exists
        if (productRepository.existsBySku(product.getSku())) {
            throw new IllegalArgumentException("Product with SKU " + product.getSku() + " already exists");
        }
        return productRepository.save(product);
    }

    public Product updateProduct(Long id, Product product) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        // Check if SKU is being changed and if the new SKU already exists
        if (!existingProduct.getSku().equals(product.getSku()) && 
            productRepository.existsBySku(product.getSku())) {
            throw new IllegalArgumentException("Product with SKU " + product.getSku() + " already exists");
        }

        // Update fields
        existingProduct.setName(product.getName());
        existingProduct.setDescription(product.getDescription());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setQuantity(product.getQuantity());
        existingProduct.setCategory(product.getCategory());
        existingProduct.setSku(product.getSku());

        return productRepository.save(existingProduct);
    }

    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        productRepository.deleteById(id);
    }
}
