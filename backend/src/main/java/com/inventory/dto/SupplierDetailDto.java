package com.inventory.dto;

import com.inventory.entity.Product;
import com.inventory.entity.Supplier;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Read-only view DTO for displaying supplier details and linked products.
 */
public class SupplierDetailDto {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private Long id;
    private String name;
    private String phone;
    private String email;
    private String address;
    private String createdAt;
    private int productCount;
    private List<String> suppliedProducts = new ArrayList<>();

    public SupplierDetailDto() {
    }

    public static SupplierDetailDto fromEntity(Supplier supplier, List<Product> products) {
        SupplierDetailDto dto = new SupplierDetailDto();
        dto.setId(supplier.getId());
        dto.setName(supplier.getName());
        dto.setPhone(supplier.getPhone());
        dto.setEmail(supplier.getEmail());
        dto.setAddress(supplier.getAddress());
        dto.setCreatedAt(supplier.getCreatedAt() != null ? supplier.getCreatedAt().format(FORMATTER) : "-");
        dto.setProductCount(products.size());
        List<String> names = new ArrayList<>();
        for (Product product : products) {
            names.add(product.getProductCode() + " - " + product.getName() + " (Qty: " + product.getAvailableQuantity() + ")");
        }
        dto.setSuppliedProducts(names);
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public int getProductCount() {
        return productCount;
    }

    public void setProductCount(int productCount) {
        this.productCount = productCount;
    }

    public List<String> getSuppliedProducts() {
        return suppliedProducts;
    }

    public void setSuppliedProducts(List<String> suppliedProducts) {
        this.suppliedProducts = suppliedProducts;
    }
}
