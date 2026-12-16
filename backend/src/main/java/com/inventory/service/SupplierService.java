package com.inventory.service;

import com.inventory.dto.SupplierDetailDto;
import com.inventory.dto.SupplierFormDto;
import com.inventory.entity.Product;
import com.inventory.entity.Supplier;
import com.inventory.exception.DuplicateResourceException;
import com.inventory.exception.InvalidOperationException;
import com.inventory.exception.ResourceNotFoundException;
import com.inventory.repository.ProductRepository;
import com.inventory.repository.SupplierRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Concrete implementation of {@link SupplierOperations} backed by MySQL via JPA.
 */
@Service
@Transactional
public class SupplierService implements SupplierOperations {

    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;

    public SupplierService(SupplierRepository supplierRepository, ProductRepository productRepository) {
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
    }

    @Override
    public Supplier createSupplier(SupplierFormDto formDto) {
        String cleanEmail = formDto.getEmail().trim().toLowerCase();
        if (supplierRepository.existsByEmailIgnoreCase(cleanEmail)) {
            throw new DuplicateResourceException("A supplier with email '" + cleanEmail + "' already exists.");
        }

        Supplier supplier = new Supplier(
                formDto.getName().trim(),
                formDto.getPhone().trim(),
                cleanEmail,
                formDto.getAddress().trim()
        );
        return supplierRepository.save(supplier);
    }

    @Override
    public Supplier updateSupplier(Long id, SupplierFormDto formDto) {
        Supplier existing = getSupplierById(id);
        String cleanEmail = formDto.getEmail().trim().toLowerCase();

        if (supplierRepository.existsByEmailIgnoreCaseAndIdNot(cleanEmail, id)) {
            throw new DuplicateResourceException("Another supplier already uses email '" + cleanEmail + "'.");
        }

        existing.setName(formDto.getName().trim());
        existing.setPhone(formDto.getPhone().trim());
        existing.setEmail(cleanEmail);
        existing.setAddress(formDto.getAddress().trim());

        return supplierRepository.save(existing);
    }

    @Override
    public void deleteSupplier(Long id) {
        Supplier existing = getSupplierById(id);
        long linkedProducts = productRepository.countBySupplierId(id);
        if (linkedProducts > 0) {
            throw new InvalidOperationException(
                    "Cannot delete supplier '" + existing.getName() + "' because " + linkedProducts
                            + " product(s) are currently assigned to them. Reassign or delete those products first.");
        }
        supplierRepository.delete(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public Supplier getSupplierById(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public SupplierDetailDto getSupplierDetails(Long id) {
        Supplier supplier = getSupplierById(id);
        List<Product> suppliedProducts = productRepository.findBySupplierIdOrderByNameAsc(id);
        return SupplierDetailDto.fromEntity(supplier, suppliedProducts);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Supplier> getAllSuppliers() {
        return supplierRepository.findAllByOrderByNameAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Supplier> searchSuppliers(String keyword, Pageable pageable) {
        String cleanKeyword = keyword != null ? keyword.trim() : null;
        return supplierRepository.searchSuppliers(cleanKeyword, pageable);
    }
}
