package com.inventory;

import com.inventory.entity.AppNotification;
import com.inventory.entity.AppNotificationType;
import com.inventory.entity.Product;
import com.inventory.repository.NotificationRepository;
import com.inventory.repository.ProductRepository;
import com.inventory.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class NotificationServiceTest {

    private NotificationRepository notificationRepository;
    private NotificationService notificationService;
    private final List<AppNotification> storedNotifications = new ArrayList<>();

    @BeforeEach
    void setUp() {
        notificationRepository = mock(NotificationRepository.class);
        ProductRepository productRepository = mock(ProductRepository.class);
        notificationService = new NotificationService(notificationRepository, productRepository);

        when(notificationRepository.findFirstByProductIdAndTypeAndResolvedAtIsNullOrderByCreatedAtDesc(
                any(Long.class), any(AppNotificationType.class)))
                .thenAnswer(invocation -> storedNotifications.stream()
                        .filter(notification -> notification.getProductId().equals(invocation.getArgument(0)))
                        .filter(notification -> notification.getType() == invocation.getArgument(1))
                        .filter(notification -> notification.getResolvedAt() == null)
                        .findFirst());
        when(notificationRepository.findByProductIdAndTypeAndResolvedAtIsNull(
                any(Long.class), any(AppNotificationType.class)))
                .thenAnswer(invocation -> storedNotifications.stream()
                        .filter(notification -> notification.getProductId().equals(invocation.getArgument(0)))
                        .filter(notification -> notification.getType() == invocation.getArgument(1))
                        .filter(notification -> notification.getResolvedAt() == null)
                        .toList());
        when(notificationRepository.findByProductIdAndResolvedAtIsNull(any(Long.class)))
                .thenAnswer(invocation -> storedNotifications.stream()
                        .filter(notification -> notification.getProductId().equals(invocation.getArgument(0)))
                        .filter(notification -> notification.getResolvedAt() == null)
                        .toList());
        when(notificationRepository.findByNotificationKey(anyString()))
                .thenAnswer(invocation -> storedNotifications.stream()
                        .filter(notification -> notification.getNotificationKey().equals(invocation.getArgument(0)))
                        .findFirst());
        when(notificationRepository.save(any(AppNotification.class)))
                .thenAnswer(invocation -> {
                    AppNotification notification = invocation.getArgument(0);
                    if (!storedNotifications.contains(notification)) {
                        storedNotifications.add(notification);
                    }
                    return notification;
                });
    }

    @Test
    void lowStockNotificationIsDeduplicatedAndResolvedWhenRestocked() {
        Product product = product(12L, 4, 5);
        LocalDate today = LocalDate.now();

        notificationService.synchronizeProductNotifications(product, today);
        String initialKey = storedNotifications.get(0).getNotificationKey();
        notificationService.synchronizeProductNotifications(product, today);

        assertEquals(1, storedNotifications.size());
        assertEquals(initialKey, storedNotifications.get(0).getNotificationKey());

        product.setAvailableQuantity(6);
        notificationService.synchronizeProductNotifications(product, today);
        assertNotNull(storedNotifications.get(0).getResolvedAt());

        product.setAvailableQuantity(4);
        notificationService.synchronizeProductNotifications(product, today);
        assertEquals(2, storedNotifications.size());
    }

    @Test
    void expiryNotificationIsCreatedOnlyOnceForAnExpiryDate() {
        LocalDate today = LocalDate.now();
        Product product = product(24L, 8, 2);
        product.setExpiryDate(today.plusDays(3));

        notificationService.synchronizeProductNotifications(product, today);
        notificationService.synchronizeProductNotifications(product, today.plusDays(1));

        assertEquals(1, storedNotifications.size());
        assertEquals(AppNotificationType.EXPIRY, storedNotifications.get(0).getType());
        assertEquals("Expires in 2 days (" + today.plusDays(3).format(
                java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy")) + ").",
                storedNotifications.get(0).getMessage());
    }

    @Test
    void expiryNotificationReopensIfStockReturnsBeforeTheSameExpiryDate() {
        LocalDate today = LocalDate.now();
        Product product = product(30L, 4, 1);
        product.setExpiryDate(today.plusDays(2));

        notificationService.synchronizeProductNotifications(product, today);
        AppNotification notification = storedNotifications.get(0);
        notification.setReadAt(LocalDateTime.now());
        product.setAvailableQuantity(0);
        notificationService.synchronizeProductNotifications(product, today);
        assertNotNull(notification.getResolvedAt());

        product.setAvailableQuantity(4);
        notificationService.synchronizeProductNotifications(product, today);

        assertEquals(2, storedNotifications.size());
        AppNotification expiryNotification = storedNotifications.stream()
                .filter(item -> item.getType() == AppNotificationType.EXPIRY)
                .findFirst()
                .orElseThrow();
        assertNull(expiryNotification.getResolvedAt());
        assertNull(expiryNotification.getReadAt());
    }

    @Test
    void markAsReadStoresReadTimestamp() {
        AppNotification notification = new AppNotification();
        notification.setNotificationKey("LOW_STOCK:test");
        notification.setType(AppNotificationType.LOW_STOCK);
        notification.setTitle("Low stock");
        notification.setMessage("Quantity is below minimum.");
        notification.setProductId(12L);
        storedNotifications.add(notification);
        notification.setId(42L);
        when(notificationRepository.findById(42L)).thenReturn(Optional.of(notification));

        notificationService.markAsRead(42L);

        assertNotNull(notification.getReadAt());
        assertTrue(notification.getReadAt().isBefore(LocalDateTime.now().plusSeconds(1)));
    }

    private Product product(Long id, int quantity, int minimumStock) {
        Product product = new Product();
        product.setId(id);
        product.setProductCode("PRD-" + id);
        product.setName("Test product");
        product.setAvailableQuantity(quantity);
        product.setMinimumStockLevel(minimumStock);
        return product;
    }
}
