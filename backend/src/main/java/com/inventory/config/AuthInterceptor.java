package com.inventory.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Protects dashboard, product, supplier, stock, report, and API routes from
 * unauthorized access by verifying an active admin {@link HttpSession}.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String SESSION_USER_ID = "LOGGED_IN_USER_ID";
    public static final String SESSION_USERNAME = "LOGGED_IN_USERNAME";
    public static final String SESSION_FULL_NAME = "LOGGED_IN_FULL_NAME";
    public static final String SESSION_ROLE = "LOGGED_IN_ROLE";

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(SESSION_USERNAME) != null) {
            return true;
        }

        String uri = request.getRequestURI();
        if (uri != null && uri.startsWith("/api/")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"status\":401,\"message\":\"Unauthorized: Please log in first.\"}");
            return false;
        }

        response.sendRedirect("/login?unauthorized=true");
        return false;
    }
}
