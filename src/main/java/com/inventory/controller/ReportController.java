package com.inventory.controller;

import com.inventory.dto.ReportSummaryDto;
import com.inventory.entity.TransactionType;
import com.inventory.service.ReportOperations;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Spring MVC controller serving printable inventory, low-stock,
 * and stock transaction history reports.
 */
@Controller
public class ReportController {

    private final ReportOperations reportService;

    public ReportController(ReportOperations reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/reports")
    public String showReports(@RequestParam(value = "txType", required = false) TransactionType txType,
                              Model model) {
        ReportSummaryDto report = reportService.getInventoryReport(txType);
        model.addAttribute("report", report);
        model.addAttribute("selectedTxType", txType);
        model.addAttribute("generatedAt", LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")));
        return "reports";
    }
}
