package com.inventory.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Centralized exception handler for both Spring MVC views and JSON API endpoints.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public Object handleNotFound(ResourceNotFoundException ex, HttpServletRequest request, Model model) {
        if (isApiRequest(request)) {
            return buildJsonError(HttpStatus.NOT_FOUND, ex.getMessage());
        }
        return renderErrorView(HttpStatus.NOT_FOUND, "Resource Not Found", ex.getMessage(), model);
    }

    @ExceptionHandler({InsufficientStockException.class, DuplicateResourceException.class, InvalidOperationException.class})
    public Object handleBusinessException(InventoryException ex, HttpServletRequest request, Model model) {
        if (isApiRequest(request)) {
            return buildJsonError(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
        return renderErrorView(HttpStatus.BAD_REQUEST, "Operation Rejected", ex.getMessage(), model);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public Object handleDataIntegrity(DataIntegrityViolationException ex, HttpServletRequest request, Model model) {
        String message = "Database constraint violation: the record may duplicate an existing value or be referenced by other data.";
        if (isApiRequest(request)) {
            return buildJsonError(HttpStatus.CONFLICT, message);
        }
        return renderErrorView(HttpStatus.CONFLICT, "Data Integrity Error", message, model);
    }

    @ExceptionHandler(DataAccessException.class)
    public Object handleDatabaseError(DataAccessException ex, HttpServletRequest request, Model model) {
        String message = "A database error occurred while processing your request. Please verify database connectivity and try again.";
        if (isApiRequest(request)) {
            return buildJsonError(HttpStatus.INTERNAL_SERVER_ERROR, message);
        }
        return renderErrorView(HttpStatus.INTERNAL_SERVER_ERROR, "Database Error", message, model);
    }

    @ExceptionHandler(Exception.class)
    public Object handleGenericError(Exception ex, HttpServletRequest request, Model model) {
        String message = "An unexpected error occurred: " + ex.getMessage();
        if (isApiRequest(request)) {
            return buildJsonError(HttpStatus.INTERNAL_SERVER_ERROR, message);
        }
        return renderErrorView(HttpStatus.INTERNAL_SERVER_ERROR, "Application Error", message, model);
    }

    private boolean isApiRequest(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String accept = request.getHeader("Accept");
        return (uri != null && uri.startsWith("/api/"))
                || (accept != null && accept.contains("application/json"));
    }

    private ResponseEntity<Map<String, Object>> buildJsonError(HttpStatus status, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }

    private String renderErrorView(HttpStatus status, String title, String message, Model model) {
        model.addAttribute("statusCode", status.value());
        model.addAttribute("errorTitle", title);
        model.addAttribute("errorMessage", message);
        return "error";
    }
}
