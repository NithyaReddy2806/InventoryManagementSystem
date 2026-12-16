package com.inventory.service;

import com.inventory.dto.ProductDetailDto;
import com.inventory.dto.ProductFormDto;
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

import java.time.LocalDate;
import java.util.List;

/**
 * Concrete implementation of {@link InventoryOperations} backed by MySQL via JPA.
 */
@Service
@Transactional
public class ProductService implements InventoryOperations {

    private final ProductRepository productRepository;
    private final SupplierRepository supplierRepository;
    private final NotificationOperations notificationService;

    public ProductService(ProductRepository productRepository,
                          SupplierRepository supplierRepository,
                          NotificationOperations notificationService) {
        this.productRepository = productRepository;
        this.supplierRepository = supplierRepository;
        this.notificationService = notificationService;
    }

    @Override
    public Product createProduct(ProductFormDto formDto) {
        String normalizedCode = formDto.getProductCode().trim().toUpperCase();
        if (productRepository.existsByProductCodeIgnoreCase(normalizedCode)) {
            throw new DuplicateResourceException("Product code '" + normalizedCode + "' already exists.");
        }

        validatePricing(formDto);
        Supplier supplier = findSupplierOrThrow(formDto.getSupplierId());

        Product product = new Product(
                normalizedCode,
                formDto.getName().trim(),
                formDto.getCategory().trim(),
                formDto.getDescription() != null ? formDto.getDescription().trim() : "",
                formDto.getPurchasePrice(),
                formDto.getSellingPrice(),
                formDto.getAvailableQuantity(),
                formDto.getMinimumStockLevel(),
                supplier
        );
        product.setExpiryDate(formDto.getExpiryDate());
        Product saved = productRepository.save(product);
        notificationService.synchronizeProductNotifications(saved, LocalDate.now());
        return saved;
    }

    @Override
    public Product updateProduct(Long id, ProductFormDto formDto) {
        Product existing = getProductById(id);
        String normalizedCode = formDto.getProductCode().trim().toUpperCase();

        if (productRepository.existsByProductCodeIgnoreCaseAndIdNot(normalizedCode, id)) {
            throw new DuplicateResourceException("Another product already uses code '" + normalizedCode + "'.");
        }

        validatePricing(formDto);
        Supplier supplier = findSupplierOrThrow(formDto.getSupplierId());

        existing.setProductCode(normalizedCode);
        existing.setName(formDto.getName().trim());
        existing.setCategory(formDto.getCategory().trim());
        existing.setDescription(formDto.getDescription() != null ? formDto.getDescription().trim() : "");
        existing.setPurchasePrice(formDto.getPurchasePrice());
        existing.setSellingPrice(formDto.getSellingPrice());
        existing.setAvailableQuantity(formDto.getAvailableQuantity());
        existing.setMinimumStockLevel(formDto.getMinimumStockLevel());
        existing.setExpiryDate(formDto.getExpiryDate());
        existing.setSupplier(supplier);

        Product saved = productRepository.save(existing);
        notificationService.synchronizeProductNotifications(saved, LocalDate.now());
        return saved;
    }

    @Override
    public void deleteProduct(Long id) {
        Product existing = getProductById(id);
        notificationService.resolveProductNotifications(id);
        productRepository.delete(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDetailDto getProductDetails(Long id) {
        return ProductDetailDto.fromEntity(getProductById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductFormDto getProductFormById(Long id) {
        Product product = getProductById(id);
        ProductFormDto dto = new ProductFormDto();
        dto.setId(product.getId());
        dto.setProductCode(product.getProductCode());
        dto.setName(product.getName());
        dto.setCategory(product.getCategory());
        dto.setDescription(product.getDescription());
        dto.setPurchasePrice(product.getPurchasePrice());
        dto.setSellingPrice(product.getSellingPrice());
        dto.setAvailableQuantity(product.getAvailableQuantity());
        dto.setMinimumStockLevel(product.getMinimumStockLevel());
        dto.setExpiryDate(product.getExpiryDate());
        dto.setSupplierId(product.getSupplier().getId());
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return productRepository.findAllByOrderByNameAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getAllCategories() {
        return productRepository.findAllDistinctCategories();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> getLowStockProducts() {
        return productRepository.findLowStockProducts();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> getProductsNeedingExpiryAttention() {
        return productRepository.findByAvailableQuantityGreaterThanAndExpiryDateLessThanEqualOrderByExpiryDateAsc(
                0, LocalDate.now().plusDays(3));
    }

    /**
     * Overloaded method delegating to the full filter signature.
     */
    @Override
    @Transactional(readOnly = true)
    public Page<Product> searchProducts(String keyword, Pageable pageable) {
        return searchProducts(keyword, null, false, pageable);
    }

    /**
     * Overloaded method supporting keyword, category, and low-stock filtering with pagination.
     */
    @Override
    @Transactional(readOnly = true)
    public Page<Product> searchProducts(String keyword, String category, boolean lowStockOnly, Pageable pageable) {
        String cleanKeyword = keyword != null ? keyword.trim() : null;
        String cleanCategory = category != null ? category.trim() : null;
        return productRepository.searchAndFilterProducts(cleanKeyword, cleanCategory, lowStockOnly, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public String generateNextProductCode() {
        long nextNumber = productRepository.count() + 1001;
        String candidate = "PRD-" + nextNumber;
        while (productRepository.existsByProductCodeIgnoreCase(candidate)) {
            nextNumber++;
            candidate = "PRD-" + nextNumber;
        }
        return candidate;
    }

    private Supplier findSupplierOrThrow(Long supplierId) {
        return supplierRepository.findById(supplierId)
                .orElseThrow(() -> new ResourceNotFoundException("Selected supplier not found with ID: " + supplierId));
    }

    private void validatePricing(ProductFormDto formDto) {
        if (formDto.getPurchasePrice() != null && formDto.getSellingPrice() != null
                && formDto.getSellingPrice().compareTo(formDto.getPurchasePrice()) < 0) {
            throw new InvalidOperationException("Selling price cannot be lower than purchase price.");
        }
    }
}
