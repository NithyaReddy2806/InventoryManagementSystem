package com.inventory.service;

import com.inventory.entity.AppNotification;
import com.inventory.entity.Product;

import java.time.LocalDate;
import java.util.List;

public interface NotificationOperations {

    List<AppNotification> getNotifications();

    long getUnreadCount();

    void markAsRead(Long notificationId);

    void synchronizeProductNotifications(Product product, LocalDate today);

    void resolveProductNotifications(Long productId);
}
