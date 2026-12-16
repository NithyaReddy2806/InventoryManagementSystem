package com.inventory.service;

import com.inventory.dto.CategoryStockDto;
import com.inventory.dto.DashboardSummaryDto;
import com.inventory.dto.ReportSummaryDto;
import com.inventory.entity.Product;
import com.inventory.entity.StockTransaction;
import com.inventory.entity.TransactionType;
import com.inventory.repository.ProductRepository;
import com.inventory.repository.StockTransactionRepository;
import com.inventory.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Aggregates live MySQL inventory data into dashboard summaries and printable reports
 * using Java Collections ({@link Map}, {@link LinkedHashMap}, {@link List}).
 */
@Service
@Transactional(readOnly = true)
public class ReportService implements ReportOperations {

    private final ProductRepository productRepository;
    private final SupplierRepository supplierRepository;
    private final StockTransactionRepository transactionRepository;

    public ReportService(ProductRepository productRepository,
                         SupplierRepository supplierRepository,
                         StockTransactionRepository transactionRepository) {
        this.productRepository = productRepository;
        this.supplierRepository = supplierRepository;
        this.transactionRepository = transactionRepository;
    }

    @Override
    public DashboardSummaryDto getDashboardSummary() {
        DashboardSummaryDto summary = new DashboardSummaryDto();
        List<Product> allProducts = productRepository.findAllByOrderByNameAsc();
        List<Product> lowStockProducts = productRepository.findLowStockProducts();

        summary.setTotalProducts(allProducts.size());
        summary.setTotalStockQuantity(safeLong(productRepository.sumTotalStockQuantity()));
        summary.setLowStockProductsCount(lowStockProducts.size());
        summary.setTotalSuppliers(supplierRepository.count());
        summary.setTotalInventoryValue(safeDecimal(productRepository.sumTotalPurchaseInventoryValue()));
        summary.setTotalSellingValue(safeDecimal(productRepository.sumTotalSellingInventoryValue()));
        summary.setTotalStockInUnits(safeLong(transactionRepository.sumQuantityByType(TransactionType.IN)));
        summary.setTotalStockOutUnits(safeLong(transactionRepository.sumQuantityByType(TransactionType.OUT)));
        summary.setRecentTransactions(transactionRepository.findTop8ByOrderByTransactionDateDescIdDesc());
        summary.setLowStockProducts(lowStockProducts);
        summary.setCategoryBreakdown(buildCategoryBreakdown(allProducts));
        return summary;
    }

    @Override
    public ReportSummaryDto getInventoryReport(TransactionType transactionFilter) {
        ReportSummaryDto report = new ReportSummaryDto();
        List<Product> allProducts = productRepository.findAllByOrderByNameAsc();
        List<Product> lowStockProducts = productRepository.findLowStockProducts();
        List<StockTransaction> transactions = (transactionFilter != null)
                ? transactionRepository.findByTransactionTypeOrderByTransactionDateDescIdDesc(transactionFilter)
                : transactionRepository.findAllByOrderByTransactionDateDescIdDesc();

        BigDecimal totalCost = safeDecimal(productRepository.sumTotalPurchaseInventoryValue());
        BigDecimal totalRetail = safeDecimal(productRepository.sumTotalSellingInventoryValue());

        report.setTotalProducts(allProducts.size());
        report.setTotalUnits(safeLong(productRepository.sumTotalStockQuantity()));
        report.setLowStockCount(lowStockProducts.size());
        report.setTotalCostValue(totalCost);
        report.setTotalRetailValue(totalRetail);
        report.setPotentialProfit(totalRetail.subtract(totalCost));
        report.setAllProducts(allProducts);
        report.setLowStockProducts(lowStockProducts);
        report.setTransactions(transactions);
        return report;
    }

    private List<CategoryStockDto> buildCategoryBreakdown(List<Product> products) {
        Map<String, CategoryStockDto> grouped = new LinkedHashMap<>();
        for (Product product : products) {
            String category = product.getCategory();
            CategoryStockDto entry = grouped.computeIfAbsent(
                    category,
                    key -> new CategoryStockDto(key, 0, 0, BigDecimal.ZERO)
            );
            entry.setProductCount(entry.getProductCount() + 1);
            entry.setTotalQuantity(entry.getTotalQuantity() + product.getAvailableQuantity());
            entry.setTotalValue(entry.getTotalValue().add(product.calculateInventoryValue()));
        }
        return new ArrayList<>(grouped.values());
    }

    private long safeLong(Long value) {
        return value != null ? value : 0L;
    }

    private BigDecimal safeDecimal(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
