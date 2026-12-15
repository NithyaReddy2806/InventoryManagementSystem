package com.inventory.service;

import com.inventory.dto.DashboardSummaryDto;
import com.inventory.dto.ReportSummaryDto;
import com.inventory.entity.TransactionType;

/**
 * Abstraction for dashboard analytics and printable inventory reports.
 */
public interface ReportOperations {

    DashboardSummaryDto getDashboardSummary();

    ReportSummaryDto getInventoryReport(TransactionType transactionFilter);
}
