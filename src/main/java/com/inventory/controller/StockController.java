package com.inventory.controller;

import com.inventory.config.AuthInterceptor;
import com.inventory.dto.StockTransactionRequestDto;
import com.inventory.entity.StockTransaction;
import com.inventory.entity.TransactionType;
import com.inventory.exception.InventoryException;
import com.inventory.service.InventoryOperations;
import com.inventory.service.StockOperations;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Spring MVC controller managing Stock IN, Stock OUT, low-stock warnings,
 * and paginated stock transaction history.
 */
@Controller
public class StockController {

    private static final int PAGE_SIZE = 10;

    private final StockOperations stockService;
    private final InventoryOperations productService;

    public StockController(StockOperations stockService, InventoryOperations productService) {
        this.stockService = stockService;
        this.productService = productService;
    }

    @GetMapping("/stock")
    public String showStockManagement(@RequestParam(value = "type", required = false) TransactionType typeFilter,
                                      @RequestParam(value = "productId", required = false) Long preselectedProductId,
                                      @RequestParam(value = "page", defaultValue = "0") int page,
                                      Model model) {
        int safePage = Math.max(page, 0);
        Page<StockTransaction> transactionPage = stockService.getTransactions(typeFilter, PageRequest.of(safePage, PAGE_SIZE));

        if (!model.containsAttribute("stockRequest")) {
            StockTransactionRequestDto dto = new StockTransactionRequestDto();
            dto.setTransactionType(TransactionType.IN);
            if (preselectedProductId != null) {
                dto.setProductId(preselectedProductId);
            }
            model.addAttribute("stockRequest", dto);
        }

        model.addAttribute("products", productService.getAllProducts());
        model.addAttribute("lowStockProducts", productService.getLowStockProducts());
        model.addAttribute("transactionPage", transactionPage);
        model.addAttribute("transactions", transactionPage.getContent());
        model.addAttribute("selectedType", typeFilter);
        model.addAttribute("currentPage", safePage);
        return "stock-management";
    }

    @PostMapping("/stock/transaction")
    public String processStockTransaction(@Valid @ModelAttribute("stockRequest") StockTransactionRequestDto stockRequest,
                                          BindingResult bindingResult,
                                          HttpSession session,
                                          RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.stockRequest", bindingResult);
            redirectAttributes.addFlashAttribute("stockRequest", stockRequest);
            return "redirect:/stock";
        }

        String performedBy = session != null && session.getAttribute(AuthInterceptor.SESSION_USERNAME) != null
                ? session.getAttribute(AuthInterceptor.SESSION_USERNAME).toString()
                : "admin";

        try {
            StockTransaction saved = stockService.recordTransaction(stockRequest, performedBy);
            String warningSuffix = saved.getProduct().isLowStock()
                    ? " Warning: Stock is now at or below minimum level (" + saved.getProduct().getMinimumStockLevel() + ")."
                    : "";
            redirectAttributes.addFlashAttribute("successMessage",
                    saved.getTransactionType().getDisplayLabel() + " of " + saved.getQuantity()
                            + " unit(s) recorded for '" + saved.getProduct().getName()
                            + "'. Updated stock: " + saved.getResultingQuantity() + "." + warningSuffix);
        } catch (InventoryException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            redirectAttributes.addFlashAttribute("stockRequest", stockRequest);
        }
        return "redirect:/stock";
    }
}
