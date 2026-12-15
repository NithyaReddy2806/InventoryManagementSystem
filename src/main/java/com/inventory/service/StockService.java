package com.inventory.service;

import com.inventory.dto.StockTransactionRequestDto;
import com.inventory.entity.Product;
import com.inventory.entity.StockTransaction;
import com.inventory.entity.TransactionType;
import com.inventory.exception.InvalidOperationException;
import com.inventory.exception.ResourceNotFoundException;
import com.inventory.repository.ProductRepository;
import com.inventory.repository.StockTransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDate;

/**
 * Coordinates Stock IN and Stock OUT operations using polymorphic
 * {@link StockTransactionProcessor} implementations stored in an {@link EnumMap}.
 */
@Service
@Transactional
public class StockService implements StockOperations {

    private final ProductRepository productRepository;
    private final StockTransactionRepository transactionRepository;
    private final NotificationOperations notificationService;
    private final Map<TransactionType, StockTransactionProcessor> processorMap;

    public StockService(ProductRepository productRepository,
                        StockTransactionRepository transactionRepository,
                        NotificationOperations notificationService,
                        List<StockTransactionProcessor> processors) {
        this.productRepository = productRepository;
        this.transactionRepository = transactionRepository;
        this.notificationService = notificationService;
        this.processorMap = new EnumMap<>(TransactionType.class);
        for (StockTransactionProcessor processor : processors) {
            this.processorMap.put(processor.getSupportedType(), processor);
        }
    }

    @Override
    public StockTransaction recordTransaction(StockTransactionRequestDto requestDto, String performedBy) {
        Product product = productRepository.findById(requestDto.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with ID: " + requestDto.getProductId()));

        StockTransactionProcessor processor = processorMap.get(requestDto.getTransactionType());
        if (processor == null) {
            throw new InvalidOperationException("Unsupported transaction type: " + requestDto.getTransactionType());
        }

        // Polymorphic invocation: executes either StockInProcessor or StockOutProcessor
        StockTransaction transaction = processor.process(
                product,
                requestDto.getQuantity(),
                requestDto.getRemarks(),
                performedBy
        );

        Product savedProduct = productRepository.save(product);
        notificationService.synchronizeProductNotifications(savedProduct, LocalDate.now());
        return transactionRepository.save(transaction);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StockTransaction> getTransactions(TransactionType filterType, Pageable pageable) {
        if (filterType != null) {
            return transactionRepository.findByTransactionTypeOrderByTransactionDateDescIdDesc(filterType, pageable);
        }
        return transactionRepository.findAllByOrderByTransactionDateDescIdDesc(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockTransaction> getRecentTransactions() {
        return transactionRepository.findTop8ByOrderByTransactionDateDescIdDesc();
    }
}
