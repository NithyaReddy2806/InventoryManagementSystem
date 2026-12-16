package com.inventory.controller;

import com.inventory.dto.SupplierDetailDto;
import com.inventory.dto.SupplierFormDto;
import com.inventory.entity.Supplier;
import com.inventory.exception.InventoryException;
import com.inventory.service.SupplierOperations;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Spring MVC controller handling Supplier CRUD, search, pagination, and detail views.
 */
@Controller
public class SupplierController {

    private static final int PAGE_SIZE = 8;

    private final SupplierOperations supplierService;

    public SupplierController(SupplierOperations supplierService) {
        this.supplierService = supplierService;
    }

    @GetMapping("/suppliers")
    public String listSuppliers(@RequestParam(value = "keyword", required = false) String keyword,
                                @RequestParam(value = "page", defaultValue = "0") int page,
                                Model model) {
        int safePage = Math.max(page, 0);
        Page<Supplier> supplierPage = supplierService.searchSuppliers(keyword, PageRequest.of(safePage, PAGE_SIZE));

        model.addAttribute("supplierPage", supplierPage);
        model.addAttribute("suppliers", supplierPage.getContent());
        model.addAttribute("keyword", keyword != null ? keyword : "");
        model.addAttribute("currentPage", safePage);

        if (!model.containsAttribute("supplierForm")) {
            model.addAttribute("supplierForm", new SupplierFormDto());
        }
        return "suppliers";
    }

    @PostMapping("/suppliers/save")
    public String saveSupplier(@Valid @ModelAttribute("supplierForm") SupplierFormDto supplierForm,
                               BindingResult bindingResult,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.supplierForm", bindingResult);
            redirectAttributes.addFlashAttribute("supplierForm", supplierForm);
            redirectAttributes.addFlashAttribute("openAddSupplierModal", true);
            return "redirect:/suppliers";
        }

        try {
            Supplier saved = supplierService.createSupplier(supplierForm);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Supplier '" + saved.getName() + "' added successfully.");
        } catch (InventoryException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            redirectAttributes.addFlashAttribute("supplierForm", supplierForm);
            redirectAttributes.addFlashAttribute("openAddSupplierModal", true);
        }
        return "redirect:/suppliers";
    }

    @PostMapping("/suppliers/update/{id}")
    public String updateSupplier(@PathVariable("id") Long id,
                                 @Valid @ModelAttribute("editSupplierForm") SupplierFormDto editForm,
                                 BindingResult bindingResult,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            String message = bindingResult.getAllErrors().get(0).getDefaultMessage();
            redirectAttributes.addFlashAttribute("errorMessage", "Validation error while updating supplier: " + message);
            return "redirect:/suppliers";
        }

        try {
            Supplier updated = supplierService.updateSupplier(id, editForm);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Supplier '" + updated.getName() + "' updated successfully.");
        } catch (InventoryException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/suppliers";
    }

    @PostMapping("/suppliers/delete/{id}")
    public String deleteSupplier(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            Supplier supplier = supplierService.getSupplierById(id);
            supplierService.deleteSupplier(id);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Supplier '" + supplier.getName() + "' deleted successfully.");
        } catch (InventoryException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/suppliers";
    }

    @GetMapping("/api/suppliers/{id}")
    @ResponseBody
    public SupplierDetailDto getSupplierDetailsJson(@PathVariable("id") Long id) {
        return supplierService.getSupplierDetails(id);
    }
}
