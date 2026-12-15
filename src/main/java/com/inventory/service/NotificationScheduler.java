package com.inventory.service;

import com.inventory.entity.Product;
import com.inventory.repository.ProductRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class NotificationScheduler {

    private final ProductRepository productRepository;
    private final NotificationOperations notificationService;

    public NotificationScheduler(ProductRepository productRepository,
                                  NotificationOperations notificationService) {
        this.productRepository = productRepository;
        this.notificationService = notificationService;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void scanOnStartup() {
        synchronizeAllProducts();
    }

    @Scheduled(cron = "0 0 8 * * *")
    public void scanDaily() {
        synchronizeAllProducts();
    }

    private void synchronizeAllProducts() {
        LocalDate today = LocalDate.now();
        for (Product product : productRepository.findAllByOrderByNameAsc()) {
            notificationService.synchronizeProductNotifications(product, today);
        }
    }
}
