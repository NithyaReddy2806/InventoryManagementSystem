package com.inventory.repository;

import com.inventory.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByProductCodeIgnoreCase(String productCode);

    boolean existsByProductCodeIgnoreCase(String productCode);

    boolean existsByProductCodeIgnoreCaseAndIdNot(String productCode, Long id);

    long countBySupplierId(Long supplierId);

    List<Product> findBySupplierIdOrderByNameAsc(Long supplierId);

    List<Product> findAllByOrderByNameAsc();

    List<Product> findByAvailableQuantityGreaterThanAndExpiryDateLessThanEqualOrderByExpiryDateAsc(
            int quantity, LocalDate expiryDate);

    @Query("SELECT DISTINCT p.category FROM Product p ORDER BY p.category ASC")
    List<String> findAllDistinctCategories();

    @Query("SELECT COALESCE(SUM(p.availableQuantity), 0) FROM Product p")
    Long sumTotalStockQuantity();

    @Query("SELECT COALESCE(SUM(p.purchasePrice * p.availableQuantity), 0) FROM Product p")
    BigDecimal sumTotalPurchaseInventoryValue();

    @Query("SELECT COALESCE(SUM(p.sellingPrice * p.availableQuantity), 0) FROM Product p")
    BigDecimal sumTotalSellingInventoryValue();

    @Query("SELECT COUNT(p) FROM Product p WHERE p.availableQuantity <= p.minimumStockLevel")
    long countLowStockProducts();

    @Query("SELECT p FROM Product p WHERE p.availableQuantity <= p.minimumStockLevel ORDER BY p.availableQuantity ASC, p.name ASC")
    List<Product> findLowStockProducts();

    @Query("""
            SELECT p FROM Product p
            WHERE (:keyword IS NULL OR :keyword = ''
                OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(p.productCode) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR CAST(p.id AS string) = :keyword)
              AND (:category IS NULL OR :category = '' OR LOWER(p.category) = LOWER(:category))
              AND (:lowStockOnly = false OR p.availableQuantity <= p.minimumStockLevel)
            ORDER BY p.id DESC
            """)
    Page<Product> searchAndFilterProducts(@Param("keyword") String keyword,
                                          @Param("category") String category,
                                          @Param("lowStockOnly") boolean lowStockOnly,
                                          Pageable pageable);
}
