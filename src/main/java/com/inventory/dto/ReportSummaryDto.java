package com.inventory.dto;

import com.inventory.entity.Product;
import com.inventory.entity.StockTransaction;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Aggregated report DTO for inventory, low-stock, and stock transaction reports.
 */
public class ReportSummaryDto {

    private long totalProducts;
    private long totalUnits;
    private long lowStockCount;
    private BigDecimal totalCostValue = BigDecimal.ZERO;
    private BigDecimal totalRetailValue = BigDecimal.ZERO;
    private BigDecimal potentialProfit = BigDecimal.ZERO;
    private List<Product> allProducts = new ArrayList<>();
    private List<Product> lowStockProducts = new ArrayList<>();
    private List<StockTransaction> transactions = new ArrayList<>();

    public ReportSummaryDto() {
    }

    public long getTotalProducts() {
        return totalProducts;
    }

    public void setTotalProducts(long totalProducts) {
        this.totalProducts = totalProducts;
    }

    public long getTotalUnits() {
        return totalUnits;
    }

    public void setTotalUnits(long totalUnits) {
        this.totalUnits = totalUnits;
    }

    public long getLowStockCount() {
        return lowStockCount;
    }

    public void setLowStockCount(long lowStockCount) {
        this.lowStockCount = lowStockCount;
    }

    public BigDecimal getTotalCostValue() {
        return totalCostValue;
    }

    public void setTotalCostValue(BigDecimal totalCostValue) {
        this.totalCostValue = totalCostValue;
    }

    public BigDecimal getTotalRetailValue() {
        return totalRetailValue;
    }

    public void setTotalRetailValue(BigDecimal totalRetailValue) {
        this.totalRetailValue = totalRetailValue;
    }

    public BigDecimal getPotentialProfit() {
        return potentialProfit;
    }

    public void setPotentialProfit(BigDecimal potentialProfit) {
        this.potentialProfit = potentialProfit;
    }

    public List<Product> getAllProducts() {
        return allProducts;
    }

    public void setAllProducts(List<Product> allProducts) {
        this.allProducts = allProducts;
    }

    public List<Product> getLowStockProducts() {
        return lowStockProducts;
    }

    public void setLowStockProducts(List<Product> lowStockProducts) {
        this.lowStockProducts = lowStockProducts;
    }

    public List<StockTransaction> getTransactions() {
        return transactions;
    }

    public void setTransactions(List<StockTransaction> transactions) {
        this.transactions = transactions;
    }
}
