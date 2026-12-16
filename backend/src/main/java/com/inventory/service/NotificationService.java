package com.inventory.service;

import com.inventory.entity.AppNotification;
import com.inventory.entity.AppNotificationType;
import com.inventory.entity.Product;
import com.inventory.exception.ResourceNotFoundException;
import com.inventory.repository.NotificationRepository;
import com.inventory.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class NotificationService implements NotificationOperations {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy");

    private final NotificationRepository notificationRepository;
    private final ProductRepository productRepository;

    public NotificationService(NotificationRepository notificationRepository, ProductRepository productRepository) {
        this.notificationRepository = notificationRepository;
        this.productRepository = productRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppNotification> getNotifications() {
        return notificationRepository.findAllByOrderByCreatedAtDescIdDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount() {
        return notificationRepository.countByReadAtIsNull();
    }

    @Override
    public void markAsRead(Long notificationId) {
        AppNotification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Notification not found with ID: " + notificationId));
        if (notification.getReadAt() == null) {
            notification.setReadAt(LocalDateTime.now());
            notificationRepository.save(notification);
        }
    }

    @Override
    public void synchronizeProductNotifications(Product product, LocalDate today) {
        synchronizeLowStockNotification(product);
        synchronizeExpiryNotification(product, today);
    }

    @Override
    public void resolveProductNotifications(Long productId) {
        LocalDateTime resolvedAt = LocalDateTime.now();
        List<AppNotification> activeNotifications =
                notificationRepository.findByProductIdAndResolvedAtIsNull(productId);
        for (AppNotification notification : activeNotifications) {
            notification.setResolvedAt(resolvedAt);
        }
        notificationRepository.saveAll(activeNotifications);
    }

    private void synchronizeLowStockNotification(Product product) {
        Optional<AppNotification> active = notificationRepository
                .findFirstByProductIdAndTypeAndResolvedAtIsNullOrderByCreatedAtDesc(
                        product.getId(), AppNotificationType.LOW_STOCK);

        boolean lowStock = product.getAvailableQuantity() != null
                && product.getMinimumStockLevel() != null
                && product.getAvailableQuantity() <= product.getMinimumStockLevel();

        if (lowStock) {
            if (active.isPresent()) {
                AppNotification notification = active.get();
                notification.setMessage(lowStockMessage(product));
                notificationRepository.save(notification);
            } else {
                AppNotification notification = newNotification(
                        "LOW_STOCK:" + product.getId() + ":" + UUID.randomUUID(),
                        AppNotificationType.LOW_STOCK,
                        product,
                        "Low stock: " + product.getName(),
                        lowStockMessage(product));
                notificationRepository.save(notification);
            }
        } else {
            active.ifPresent(notification -> resolve(notification));
        }
    }

    private void synchronizeExpiryNotification(Product product, LocalDate today) {
        List<AppNotification> active = notificationRepository
                .findByProductIdAndTypeAndResolvedAtIsNull(product.getId(), AppNotificationType.EXPIRY);

        boolean hasStock = product.getAvailableQuantity() != null && product.getAvailableQuantity() > 0;
        LocalDate expiryDate = product.getExpiryDate();
        boolean approachingExpiry = hasStock && expiryDate != null
                && !expiryDate.isAfter(today.plusDays(3));

        if (!approachingExpiry) {
            active.forEach(this::resolve);
            return;
        }

        String key = "EXPIRY:" + product.getId() + ":" + expiryDate;
        String message = expiryMessage(expiryDate, today);
        Optional<AppNotification> existing = notificationRepository.findByNotificationKey(key);
        if (existing.isPresent()) {
            AppNotification notification = existing.get();
            notification.setProductCode(product.getProductCode());
            notification.setProductName(product.getName());
            notification.setTitle("Expiry alert: " + product.getName());
            notification.setMessage(message);
            if (notification.getResolvedAt() != null) {
                notification.setResolvedAt(null);
                notification.setReadAt(null);
            }
            notificationRepository.save(notification);
        } else {
            AppNotification notification = newNotification(
                    key,
                    AppNotificationType.EXPIRY,
                    product,
                    "Expiry alert: " + product.getName(),
                    message);
            notificationRepository.save(notification);
        }

        active.stream()
                .filter(notification -> !key.equals(notification.getNotificationKey()))
                .forEach(this::resolve);
    }

    private AppNotification newNotification(String key,
                                            AppNotificationType type,
                                            Product product,
                                            String title,
                                            String message) {
        AppNotification notification = new AppNotification();
        notification.setNotificationKey(key);
        notification.setType(type);
        notification.setProductId(product.getId());
        notification.setProductCode(product.getProductCode());
        notification.setProductName(product.getName());
        notification.setTitle(title);
        notification.setMessage(message);
        return notification;
    }

    private String lowStockMessage(Product product) {
        return "Available quantity is " + product.getAvailableQuantity()
                + ", at or below the minimum level of " + product.getMinimumStockLevel() + ".";
    }

    private String expiryMessage(LocalDate expiryDate, LocalDate today) {
        long daysUntilExpiry = ChronoUnit.DAYS.between(today, expiryDate);
        String status;
        if (daysUntilExpiry < 0) {
            long daysExpired = Math.abs(daysUntilExpiry);
            status = "Expired " + daysExpired + (daysExpired == 1 ? " day ago" : " days ago");
        } else if (daysUntilExpiry == 0) {
            status = "Expires today";
        } else {
            status = "Expires in " + daysUntilExpiry + (daysUntilExpiry == 1 ? " day" : " days");
        }
        return status + " (" + expiryDate.format(DATE_FORMAT) + ").";
    }

    private void resolve(AppNotification notification) {
        if (notification.getResolvedAt() == null) {
            notification.setResolvedAt(LocalDateTime.now());
            notificationRepository.save(notification);
        }
    }
}
