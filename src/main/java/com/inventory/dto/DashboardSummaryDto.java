package com.inventory.dto;

import com.inventory.entity.Product;
import com.inventory.entity.StockTransaction;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Aggregated summary metrics and chart datasets displayed on the main dashboard.
 */
public class DashboardSummaryDto {

    private long totalProducts;
    private long totalStockQuantity;
    private long lowStockProductsCount;
    private long totalSuppliers;
    private BigDecimal totalInventoryValue = BigDecimal.ZERO;
    private BigDecimal totalSellingValue = BigDecimal.ZERO;
    private long totalStockInUnits;
    private long totalStockOutUnits;
    private List<StockTransaction> recentTransactions = new ArrayList<>();
    private List<Product> lowStockProducts = new ArrayList<>();
    private List<CategoryStockDto> categoryBreakdown = new ArrayList<>();

    public DashboardSummaryDto() {
    }

    public long getTotalProducts() {
        return totalProducts;
    }

    public void setTotalProducts(long totalProducts) {
        this.totalProducts = totalProducts;
    }

    public long getTotalStockQuantity() {
        return totalStockQuantity;
    }

    public void setTotalStockQuantity(long totalStockQuantity) {
        this.totalStockQuantity = totalStockQuantity;
    }

    public long getLowStockProductsCount() {
        return lowStockProductsCount;
    }

    public void setLowStockProductsCount(long lowStockProductsCount) {
        this.lowStockProductsCount = lowStockProductsCount;
    }

    public long getTotalSuppliers() {
        return totalSuppliers;
    }

    public void setTotalSuppliers(long totalSuppliers) {
        this.totalSuppliers = totalSuppliers;
    }

    public BigDecimal getTotalInventoryValue() {
        return totalInventoryValue;
    }

    public void setTotalInventoryValue(BigDecimal totalInventoryValue) {
        this.totalInventoryValue = totalInventoryValue;
    }

    public BigDecimal getTotalSellingValue() {
        return totalSellingValue;
    }

    public void setTotalSellingValue(BigDecimal totalSellingValue) {
        this.totalSellingValue = totalSellingValue;
    }

    public long getTotalStockInUnits() {
        return totalStockInUnits;
    }

    public void setTotalStockInUnits(long totalStockInUnits) {
        this.totalStockInUnits = totalStockInUnits;
    }

    public long getTotalStockOutUnits() {
        return totalStockOutUnits;
    }

    public void setTotalStockOutUnits(long totalStockOutUnits) {
        this.totalStockOutUnits = totalStockOutUnits;
    }

    public List<StockTransaction> getRecentTransactions() {
        return recentTransactions;
    }

    public void setRecentTransactions(List<StockTransaction> recentTransactions) {
        this.recentTransactions = recentTransactions;
    }

    public List<Product> getLowStockProducts() {
        return lowStockProducts;
    }

    public void setLowStockProducts(List<Product> lowStockProducts) {
        this.lowStockProducts = lowStockProducts;
    }

    public List<CategoryStockDto> getCategoryBreakdown() {
        return categoryBreakdown;
    }

    public void setCategoryBreakdown(List<CategoryStockDto> categoryBreakdown) {
        this.categoryBreakdown = categoryBreakdown;
    }
}
