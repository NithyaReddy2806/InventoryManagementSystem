package com.inventory.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventory.dto.CategoryStockDto;
import com.inventory.dto.DashboardSummaryDto;
import com.inventory.dto.ExpiryAlertDto;
import com.inventory.entity.Product;
import com.inventory.service.InventoryOperations;
import com.inventory.service.ReportOperations;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Serves the main inventory analytics dashboard backed by live MySQL metrics.
 */
@Controller
public class DashboardController {

    private final ReportOperations reportService;
    private final InventoryOperations inventoryService;
    private final ObjectMapper objectMapper;

    public DashboardController(ReportOperations reportService,
                               InventoryOperations inventoryService,
                               ObjectMapper objectMapper) {
        this.reportService = reportService;
        this.inventoryService = inventoryService;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/dashboard")
    public String showDashboard(Model model) {
        DashboardSummaryDto summary = reportService.getDashboardSummary();
        model.addAttribute("summary", summary);

        LocalDate today = LocalDate.now();
        List<ExpiryAlertDto> expiryAlerts = inventoryService.getProductsNeedingExpiryAttention().stream()
                .map(product -> toExpiryAlert(product, today))
                .toList();
        model.addAttribute("expiryAlerts", expiryAlerts);

        List<String> categoryLabels = summary.getCategoryBreakdown().stream()
                .map(CategoryStockDto::getCategory)
                .toList();
        List<Long> categoryQuantities = summary.getCategoryBreakdown().stream()
                .map(CategoryStockDto::getTotalQuantity)
                .toList();

        model.addAttribute("categoryLabelsJson", toJson(categoryLabels));
        model.addAttribute("categoryQuantitiesJson", toJson(categoryQuantities));
        return "dashboard";
    }

    private ExpiryAlertDto toExpiryAlert(Product product, LocalDate today) {
        return new ExpiryAlertDto(product, ChronoUnit.DAYS.between(today, product.getExpiryDate()));
    }

    private String toJson(Object data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (JsonProcessingException ex) {
            return "[]";
        }
    }
}
