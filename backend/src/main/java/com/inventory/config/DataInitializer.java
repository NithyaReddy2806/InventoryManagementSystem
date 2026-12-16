package com.inventory.config;

import com.inventory.dto.StockTransactionRequestDto;
import com.inventory.entity.Product;
import com.inventory.entity.Supplier;
import com.inventory.entity.TransactionType;
import com.inventory.entity.User;
import com.inventory.repository.ProductRepository;
import com.inventory.repository.SupplierRepository;
import com.inventory.repository.UserRepository;
import com.inventory.service.StockOperations;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Seeds the configurable demo admin user and optional starter inventory records
 * into the MySQL database on first startup when tables are empty.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final StockOperations stockService;
    private final AppAuthProperties authProperties;

    @Value("${app.seed-sample-data:true}")
    private boolean seedSampleData;

    public DataInitializer(UserRepository userRepository,
                           SupplierRepository supplierRepository,
                           ProductRepository productRepository,
                           StockOperations stockService,
                           AppAuthProperties authProperties) {
        this.userRepository = userRepository;
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
        this.stockService = stockService;
        this.authProperties = authProperties;
    }

    @Override
    public void run(String... args) {
        seedAdminUser();
        if (seedSampleData && supplierRepository.count() == 0 && productRepository.count() == 0) {
            seedInitialInventory();
        }
    }

    private void seedAdminUser() {
        String username = authProperties.getUsername().trim();
        String password = authProperties.getPassword();
        if (password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "Configure app.admin.password with the APP_ADMIN_PASSWORD environment variable.");
        }
        String expectedHash = PasswordUtil.hashPassword(password);

        User admin = userRepository.findByUsernameIgnoreCase(username)
                .orElseGet(() -> new User(username, expectedHash, authProperties.getFullName(), "ADMIN"));

        admin.setPasswordHash(expectedHash);
        admin.setFullName(authProperties.getFullName());
        admin.setActive(true);
        userRepository.save(admin);
    }

    private void seedInitialInventory() {
        Supplier techSource = supplierRepository.save(new Supplier(
                "TechSource Distributors",
                "+91 98450 11223",
                "sales@techsource.in",
                "42 Electronics City Phase 1, Bengaluru, KA 560100"
        ));
        Supplier apexOffice = supplierRepository.save(new Supplier(
                "Apex Office Essentials",
                "+91 98801 44556",
                "orders@apexoffice.com",
                "18 MG Road, Commercial Complex, Bengaluru, KA 560001"
        ));
        Supplier novaHardware = supplierRepository.save(new Supplier(
                "Nova Peripherals & Cables",
                "+91 97310 77889",
                "support@novaperipherals.in",
                "77 Industrial Estate, Peenya, Bengaluru, KA 560058"
        ));

        List<Product> products = productRepository.saveAll(List.of(
                new Product("PRD-1001", "Dell Latitude 5440 Laptop", "Electronics",
                        "14-inch business laptop, Intel Core i5, 16GB RAM, 512GB SSD",
                        new BigDecimal("54000.00"), new BigDecimal("62500.00"), 18, 5, techSource),
                new Product("PRD-1002", "Logitech MX Master 3S Mouse", "Accessories",
                        "Wireless ergonomic productivity mouse with USB-C fast charging",
                        new BigDecimal("6200.00"), new BigDecimal("7995.00"), 32, 10, novaHardware),
                new Product("PRD-1003", "HP LaserJet Pro Printer", "Electronics",
                        "Monochrome wireless office laser printer with duplex printing",
                        new BigDecimal("16500.00"), new BigDecimal("19900.00"), 4, 5, techSource),
                new Product("PRD-1004", "Ergonomic Mesh Office Chair", "Furniture",
                        "Adjustable lumbar support, breathable mesh back, swivel base",
                        new BigDecimal("7800.00"), new BigDecimal("10499.00"), 14, 4, apexOffice),
                new Product("PRD-1005", "A4 Copier Paper (500 Sheets)", "Stationery",
                        "80 GSM bright white multi-purpose printing paper ream",
                        new BigDecimal("240.00"), new BigDecimal("320.00"), 8, 15, apexOffice),
                new Product("PRD-1006", "Cat6 Ethernet Patch Cable 5m", "Networking",
                        "High-speed Gigabit RJ45 shielded LAN cable",
                        new BigDecimal("210.00"), new BigDecimal("350.00"), 65, 20, novaHardware)
        ));

        recordSeedTransaction(products.get(0).getId(), TransactionType.IN, 6, "Initial warehouse stock audit", "admin");
        recordSeedTransaction(products.get(1).getId(), TransactionType.OUT, 4, "Issued to IT Engineering team", "admin");
        recordSeedTransaction(products.get(2).getId(), TransactionType.OUT, 2, "Dispatched to Branch Office", "admin");
        recordSeedTransaction(products.get(4).getId(), TransactionType.OUT, 10, "Monthly department stationery issue", "admin");
    }

    private void recordSeedTransaction(Long productId, TransactionType type, int qty, String remarks, String actor) {
        StockTransactionRequestDto request = new StockTransactionRequestDto();
        request.setProductId(productId);
        request.setTransactionType(type);
        request.setQuantity(qty);
        request.setRemarks(remarks);
        stockService.recordTransaction(request, actor);
    }
}
