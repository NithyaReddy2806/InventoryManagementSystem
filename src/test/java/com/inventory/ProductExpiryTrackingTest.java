package com.inventory;

import com.inventory.dto.ExpiryAlertDto;
import com.inventory.dto.ProductFormDto;
import com.inventory.entity.Product;
import com.inventory.entity.Supplier;
import com.inventory.repository.ProductRepository;
import com.inventory.repository.SupplierRepository;
import com.inventory.service.NotificationOperations;
import com.inventory.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProductExpiryTrackingTest {

    private ProductRepository productRepository;
    private SupplierRepository supplierRepository;
    private NotificationOperations notificationService;
    private ProductService productService;
    private Supplier supplier;

    @BeforeEach
    void setUp() {
        productRepository = mock(ProductRepository.class);
        supplierRepository = mock(SupplierRepository.class);
        notificationService = mock(NotificationOperations.class);
        productService = new ProductService(productRepository, supplierRepository, notificationService);
        supplier = new Supplier("TechSource", "+91 98450 11223", "sales@techsource.in", "Bengaluru");
        supplier.setId(7L);
    }

    @Test
    void createProductPersistsExpiryDate() {
        LocalDate expiryDate = LocalDate.now().plusDays(3);
        ProductFormDto form = productForm(expiryDate);
        when(supplierRepository.findById(7L)).thenReturn(Optional.of(supplier));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Product saved = productService.createProduct(form);

        assertEquals(expiryDate, saved.getExpiryDate());
    }

    @Test
    void editingProductFormRetainsExpiryDate() {
        LocalDate expiryDate = LocalDate.now().plusDays(3);
        Product product = new Product("PRD-1001", "Milk", "Grocery", "", new BigDecimal("10.00"),
                new BigDecimal("12.00"), 5, 1, supplier);
        product.setId(1L);
        product.setExpiryDate(expiryDate);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        ProductFormDto form = productService.getProductFormById(1L);

        assertEquals(expiryDate, form.getExpiryDate());
    }

    @Test
    void expiryAttentionSearchIncludesTheNextThreeDaysAndOnlyInStockProducts() {
        productService.getProductsNeedingExpiryAttention();

        verify(productRepository).findByAvailableQuantityGreaterThanAndExpiryDateLessThanEqualOrderByExpiryDateAsc(
                0, LocalDate.now().plusDays(3));
    }

    @Test
    void expiryAlertDescribesThreeDaysRemaining() {
        Product product = new Product();
        ExpiryAlertDto alert = new ExpiryAlertDto(product, 3);

        assertEquals("Expires in 3 days", alert.getStatus());
    }

    private ProductFormDto productForm(LocalDate expiryDate) {
        ProductFormDto form = new ProductFormDto();
        form.setProductCode("PRD-1001");
        form.setName("Milk");
        form.setCategory("Grocery");
        form.setPurchasePrice(new BigDecimal("10.00"));
        form.setSellingPrice(new BigDecimal("12.00"));
        form.setAvailableQuantity(5);
        form.setMinimumStockLevel(1);
        form.setSupplierId(7L);
        form.setExpiryDate(expiryDate);
        return form;
    }
}
