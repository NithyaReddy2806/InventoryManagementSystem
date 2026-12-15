package com.inventory.controller;

import com.inventory.service.NotificationOperations;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class NotificationController {

    private final NotificationOperations notificationService;

    public NotificationController(NotificationOperations notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping("/notifications/{id}/read")
    public String markAsRead(@PathVariable("id") Long id,
                             @RequestParam(value = "returnTo", required = false) String returnTo) {
        notificationService.markAsRead(id);
        return "redirect:" + safeReturnPath(returnTo);
    }

    private String safeReturnPath(String returnTo) {
        if (returnTo == null || returnTo.startsWith("//") || returnTo.contains("\\")
                || returnTo.contains("://")) {
            return "/dashboard";
        }
        if (returnTo.matches("^/(dashboard|products(?:/[^?#]*)?|stock(?:/[^?#]*)?|suppliers(?:/[^?#]*)?|reports(?:/[^?#]*)?)$")) {
            return returnTo;
        }
        return "/dashboard";
    }
}
