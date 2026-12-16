package com.inventory.service;

import com.inventory.dto.StockTransactionRequestDto;
import com.inventory.entity.StockTransaction;
import com.inventory.entity.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Abstraction for stock management and transaction history queries.
 */
public interface StockOperations {

    StockTransaction recordTransaction(StockTransactionRequestDto requestDto, String performedBy);

    Page<StockTransaction> getTransactions(TransactionType filterType, Pageable pageable);

    List<StockTransaction> getRecentTransactions();
}
