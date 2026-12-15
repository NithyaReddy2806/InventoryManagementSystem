package com.inventory.controller;

import com.inventory.config.AuthInterceptor;
import com.inventory.dto.LoginRequestDto;
import com.inventory.entity.User;
import com.inventory.service.AuthOperations;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

/**
 * Handles admin login, session lifecycle, and logout.
 */
@Controller
public class AuthController {

    private final AuthOperations authService;

    public AuthController(AuthOperations authService) {
        this.authService = authService;
    }

    @GetMapping("/")
    public String home(HttpSession session) {
        if (session != null && session.getAttribute(AuthInterceptor.SESSION_USERNAME) != null) {
            return "redirect:/dashboard";
        }
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String showLoginPage(@RequestParam(value = "unauthorized", required = false) Boolean unauthorized,
                                @RequestParam(value = "logout", required = false) Boolean logout,
                                HttpSession session,
                                Model model) {
        if (session != null && session.getAttribute(AuthInterceptor.SESSION_USERNAME) != null) {
            return "redirect:/dashboard";
        }

        if (!model.containsAttribute("loginRequest")) {
            model.addAttribute("loginRequest", new LoginRequestDto());
        }
        if (Boolean.TRUE.equals(unauthorized)) {
            model.addAttribute("warningMessage", "Please sign in to access the Inventory Management dashboard.");
        }
        if (Boolean.TRUE.equals(logout)) {
            model.addAttribute("successMessage", "You have been logged out safely.");
        }
        return "login";
    }

    @PostMapping("/login")
    public String processLogin(@Valid @ModelAttribute("loginRequest") LoginRequestDto loginRequest,
                               BindingResult bindingResult,
                               HttpServletRequest request,
                               Model model) {
        if (bindingResult.hasErrors()) {
            return "login";
        }

        Optional<User> authenticatedUser = authService.authenticate(
                loginRequest.getUsername(),
                loginRequest.getPassword()
        );

        if (authenticatedUser.isEmpty()) {
            model.addAttribute("errorMessage", "Invalid username or password. Please try again.");
            return "login";
        }

        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        HttpSession newSession = request.getSession(true);
        User user = authenticatedUser.get();
        newSession.setAttribute(AuthInterceptor.SESSION_USER_ID, user.getId());
        newSession.setAttribute(AuthInterceptor.SESSION_USERNAME, user.getUsername());
        newSession.setAttribute(AuthInterceptor.SESSION_FULL_NAME, user.getFullName());
        newSession.setAttribute(AuthInterceptor.SESSION_ROLE, user.getRole());

        return "redirect:/dashboard";
    }

    @PostMapping("/logout")
    public String logoutPost(HttpServletRequest request, RedirectAttributes redirectAttributes) {
        invalidateSession(request);
        redirectAttributes.addAttribute("logout", "true");
        return "redirect:/login";
    }

    @GetMapping("/logout")
    public String logoutGet(HttpServletRequest request, RedirectAttributes redirectAttributes) {
        invalidateSession(request);
        redirectAttributes.addAttribute("logout", "true");
        return "redirect:/login";
    }

    private void invalidateSession(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }
}
