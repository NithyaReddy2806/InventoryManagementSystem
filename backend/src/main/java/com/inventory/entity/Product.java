package com.inventory.entity;

import com.inventory.exception.InsufficientStockException;
import com.inventory.exception.InvalidOperationException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents an inventory item stored in the {@code products} table.
 *
 * <p>Demonstrates ENCAPSULATION by protecting stock quantity invariants inside
 * {@link #increaseStock(int)} and {@link #decreaseStock(int)} rather than allowing
 * arbitrary external mutation without validation.</p>
 */
@Entity
@Table(name = "products")
public class Product extends BaseEntity {

    @NotBlank(message = "Product code / ID is required")
    @Size(min = 2, max = 30, message = "Product code must be between 2 and 30 characters")
    @Column(name = "product_code", nullable = false, unique = true, length = 30)
    private String productCode;

    @NotBlank(message = "Product name is required")
    @Size(min = 2, max = 150, message = "Product name must be between 2 and 150 characters")
    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @NotBlank(message = "Category is required")
    @Size(min = 2, max = 80, message = "Category must be between 2 and 80 characters")
    @Column(name = "category", nullable = false, length = 80)
    private String category;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    @Column(name = "description", length = 500)
    private String description;

    @NotNull(message = "Purchase price is required")
    @DecimalMin(value = "0.00", message = "Purchase price cannot be negative")
    @Column(name = "purchase_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal purchasePrice;

    @NotNull(message = "Selling price is required")
    @DecimalMin(value = "0.00", message = "Selling price cannot be negative")
    @Column(name = "selling_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal sellingPrice;

    @NotNull(message = "Available quantity is required")
    @Min(value = 0, message = "Available quantity cannot be negative")
    @Column(name = "available_quantity", nullable = false)
    private Integer availableQuantity = 0;

    @NotNull(message = "Minimum stock level is required")
    @Min(value = 0, message = "Minimum stock level cannot be negative")
    @Column(name = "minimum_stock_level", nullable = false)
    private Integer minimumStockLevel = 5;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @NotNull(message = "Supplier is required")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @OneToMany(mappedBy = "product", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<StockTransaction> transactions = new ArrayList<>();

    public Product() {
        super();
    }

    public Product(String productCode,
                   String name,
                   String category,
                   String description,
                   BigDecimal purchasePrice,
                   BigDecimal sellingPrice,
                   Integer availableQuantity,
                   Integer minimumStockLevel,
                   Supplier supplier) {
        super();
        this.productCode = productCode;
        this.name = name;
        this.category = category;
        this.description = description;
        this.purchasePrice = purchasePrice;
        this.sellingPrice = sellingPrice;
        this.availableQuantity = availableQuantity;
        this.minimumStockLevel = minimumStockLevel;
        this.supplier = supplier;
    }

    /**
     * Domain behavior: adds positive quantity to available stock.
     */
    public void increaseStock(int amount) {
        if (amount <= 0) {
            throw new InvalidOperationException("Stock IN quantity must be greater than zero.");
        }
        this.availableQuantity = (this.availableQuantity == null ? 0 : this.availableQuantity) + amount;
    }

    /**
     * Domain behavior: deducts positive quantity while enforcing non-negative stock invariant.
     */
    public void decreaseStock(int amount) {
        if (amount <= 0) {
            throw new InvalidOperationException("Stock OUT quantity must be greater than zero.");
        }
        int current = this.availableQuantity == null ? 0 : this.availableQuantity;
        if (amount > current) {
            throw new InsufficientStockException(
                    "Insufficient stock for '" + this.name + "'. Available: " + current + ", requested: " + amount);
        }
        this.availableQuantity = current - amount;
    }

    public boolean isLowStock() {
        if (availableQuantity == null || minimumStockLevel == null) {
            return false;
        }
        return availableQuantity <= minimumStockLevel;
    }

    public BigDecimal calculateInventoryValue() {
        if (purchasePrice == null || availableQuantity == null) {
            return BigDecimal.ZERO;
        }
        return purchasePrice.multiply(BigDecimal.valueOf(availableQuantity));
    }

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPurchasePrice() {
        return purchasePrice;
    }

    public void setPurchasePrice(BigDecimal purchasePrice) {
        this.purchasePrice = purchasePrice;
    }

    public BigDecimal getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(BigDecimal sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public Integer getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(Integer availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    public Integer getMinimumStockLevel() {
        return minimumStockLevel;
    }

    public void setMinimumStockLevel(Integer minimumStockLevel) {
        this.minimumStockLevel = minimumStockLevel;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
    }

    public List<StockTransaction> getTransactions() {
        return transactions;
    }

    public void setTransactions(List<StockTransaction> transactions) {
        this.transactions = transactions;
    }
}
