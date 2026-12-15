package com.inventory.service;

import com.inventory.dto.ProductDetailDto;
import com.inventory.dto.ProductFormDto;
import com.inventory.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Abstraction for inventory product operations.
 * Demonstrates Java ABSTRACTION and METHOD OVERLOADING ({@code searchProducts}).
 */
public interface InventoryOperations {

    Product createProduct(ProductFormDto formDto);

    Product updateProduct(Long id, ProductFormDto formDto);

    void deleteProduct(Long id);

    Product getProductById(Long id);

    ProductDetailDto getProductDetails(Long id);

    ProductFormDto getProductFormById(Long id);

    List<Product> getAllProducts();

    List<String> getAllCategories();

    List<Product> getLowStockProducts();

    List<Product> getProductsNeedingExpiryAttention();

    /**
     * Overloaded search: filters products by keyword across all categories.
     */
    Page<Product> searchProducts(String keyword, Pageable pageable);

    /**
     * Overloaded search: filters products by keyword, category, and low-stock status.
     */
    Page<Product> searchProducts(String keyword, String category, boolean lowStockOnly, Pageable pageable);

    String generateNextProductCode();
}
