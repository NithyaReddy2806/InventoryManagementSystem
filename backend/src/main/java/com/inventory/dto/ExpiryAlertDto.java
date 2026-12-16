package com.inventory.dto;

import com.inventory.entity.Product;

public class ExpiryAlertDto {

    private final Product product;
    private final long daysUntilExpiry;

    public ExpiryAlertDto(Product product, long daysUntilExpiry) {
        this.product = product;
        this.daysUntilExpiry = daysUntilExpiry;
    }

    public Product getProduct() {
        return product;
    }

    public long getDaysUntilExpiry() {
        return daysUntilExpiry;
    }

    public String getStatus() {
        if (daysUntilExpiry < 0) {
            long daysExpired = Math.abs(daysUntilExpiry);
            return "Expired " + daysExpired + (daysExpired == 1 ? " day ago" : " days ago");
        }
        if (daysUntilExpiry == 0) {
            return "Expires today";
        }
        return "Expires in " + daysUntilExpiry + (daysUntilExpiry == 1 ? " day" : " days");
    }
}
