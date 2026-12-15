package com.inventory.repository;

import com.inventory.entity.StockTransaction;
import com.inventory.entity.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockTransactionRepository extends JpaRepository<StockTransaction, Long> {

    List<StockTransaction> findTop8ByOrderByTransactionDateDescIdDesc();

    Page<StockTransaction> findAllByOrderByTransactionDateDescIdDesc(Pageable pageable);

    Page<StockTransaction> findByTransactionTypeOrderByTransactionDateDescIdDesc(TransactionType transactionType, Pageable pageable);

    @Query("SELECT COALESCE(SUM(t.quantity), 0) FROM StockTransaction t WHERE t.transactionType = :type")
    Long sumQuantityByType(@Param("type") TransactionType type);

    List<StockTransaction> findAllByOrderByTransactionDateDescIdDesc();

    List<StockTransaction> findByTransactionTypeOrderByTransactionDateDescIdDesc(TransactionType transactionType);
}
