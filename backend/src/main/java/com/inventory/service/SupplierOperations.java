package com.inventory.service;

import com.inventory.dto.SupplierDetailDto;
import com.inventory.dto.SupplierFormDto;
import com.inventory.entity.Supplier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Abstraction for supplier management operations.
 */
public interface SupplierOperations {

    Supplier createSupplier(SupplierFormDto formDto);

    Supplier updateSupplier(Long id, SupplierFormDto formDto);

    void deleteSupplier(Long id);

    Supplier getSupplierById(Long id);

    SupplierDetailDto getSupplierDetails(Long id);

    List<Supplier> getAllSuppliers();

    Page<Supplier> searchSuppliers(String keyword, Pageable pageable);
}
