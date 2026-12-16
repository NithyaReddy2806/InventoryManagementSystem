package com.inventory.dto;

import java.math.BigDecimal;

/**
 * Aggregated category metrics used for dashboard charts and reports.
 */
public class CategoryStockDto {

    private String category;
    private long productCount;
    private long totalQuantity;
    private BigDecimal totalValue;

    public CategoryStockDto() {
    }

    public CategoryStockDto(String category, long productCount, long totalQuantity, BigDecimal totalValue) {
        this.category = category;
        this.productCount = productCount;
        this.totalQuantity = totalQuantity;
        this.totalValue = totalValue;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public long getProductCount() {
        return productCount;
    }

    public void setProductCount(long productCount) {
        this.productCount = productCount;
    }

    public long getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(long totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public BigDecimal getTotalValue() {
        return totalValue;
    }

    public void setTotalValue(BigDecimal totalValue) {
        this.totalValue = totalValue;
    }
}
