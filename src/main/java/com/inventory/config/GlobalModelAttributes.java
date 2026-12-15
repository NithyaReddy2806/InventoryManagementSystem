package com.inventory.config;

import com.inventory.entity.AppNotification;
import com.inventory.service.NotificationOperations;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

/**
 * Exposes common UI attributes (currency symbol, active path, logged-in user)
 * across all Thymeleaf views.
 */
@ControllerAdvice
public class GlobalModelAttributes {

    private final NotificationOperations notificationService;

    @Value("${app.currency-symbol:₹}")
    private String currencySymbol;

    public GlobalModelAttributes(NotificationOperations notificationService) {
        this.notificationService = notificationService;
    }

    @ModelAttribute("currencySymbol")
    public String currencySymbol() {
        return currencySymbol;
    }

    @ModelAttribute("currentPath")
    public String currentPath(HttpServletRequest request) {
        return request.getRequestURI();
    }

    @ModelAttribute("loggedInUsername")
    public String loggedInUsername(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object username = session.getAttribute(AuthInterceptor.SESSION_USERNAME);
        return username != null ? username.toString() : null;
    }

    @ModelAttribute("loggedInFullName")
    public String loggedInFullName(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object fullName = session.getAttribute(AuthInterceptor.SESSION_FULL_NAME);
        return fullName != null ? fullName.toString() : "Administrator";
    }

    @ModelAttribute
    public void addNotificationAttributes(Model model, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute(AuthInterceptor.SESSION_USERNAME) == null
                || request.getRequestURI().startsWith("/api/")) {
            model.addAttribute("notifications", List.of());
            model.addAttribute("unreadNotificationCount", 0L);
            return;
        }

        model.addAttribute("notifications", notificationService.getNotifications());
        model.addAttribute("unreadNotificationCount", notificationService.getUnreadCount());
    }
}
