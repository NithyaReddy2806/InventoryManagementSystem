package com.inventory.repository;

import com.inventory.entity.AppNotification;
import com.inventory.entity.AppNotificationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRepository extends JpaRepository<AppNotification, Long> {

    List<AppNotification> findAllByOrderByCreatedAtDescIdDesc();

    long countByReadAtIsNull();

    Optional<AppNotification> findByNotificationKey(String notificationKey);

    Optional<AppNotification> findFirstByProductIdAndTypeAndResolvedAtIsNullOrderByCreatedAtDesc(
            Long productId, AppNotificationType type);

    List<AppNotification> findByProductIdAndTypeAndResolvedAtIsNull(Long productId, AppNotificationType type);

    List<AppNotification> findByProductIdAndResolvedAtIsNull(Long productId);
}
