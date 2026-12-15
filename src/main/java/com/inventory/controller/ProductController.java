package com.inventory.controller;

import com.inventory.dto.ProductDetailDto;
import com.inventory.dto.ProductFormDto;
import com.inventory.entity.Product;
import com.inventory.exception.InventoryException;
import com.inventory.service.InventoryOperations;
import com.inventory.service.SupplierOperations;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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
 * Spring MVC controller managing Product CRUD, search, category filtering,
 * low-stock filtering, pagination, and product detail retrieval.
 */
@Controller
public class ProductController {

    private static final int PAGE_SIZE = 8;

    private final InventoryOperations productService;
    private final SupplierOperations supplierService;

    public ProductController(InventoryOperations productService, SupplierOperations supplierService) {
        this.productService = productService;
        this.supplierService = supplierService;
    }

    @GetMapping("/products")
    public String listProducts(@RequestParam(value = "keyword", required = false) String keyword,
                               @RequestParam(value = "category", required = false) String category,
                               @RequestParam(value = "lowStock", defaultValue = "false") boolean lowStockOnly,
                               @RequestParam(value = "page", defaultValue = "0") int page,
                               Model model) {
        int safePage = Math.max(page, 0);
        Pageable pageable = PageRequest.of(safePage, PAGE_SIZE);
        Page<Product> productPage = productService.searchProducts(keyword, category, lowStockOnly, pageable);

        model.addAttribute("productPage", productPage);
        model.addAttribute("products", productPage.getContent());
        model.addAttribute("categories", productService.getAllCategories());
        model.addAttribute("keyword", keyword != null ? keyword : "");
        model.addAttribute("selectedCategory", category != null ? category : "");
        model.addAttribute("lowStockOnly", lowStockOnly);
        model.addAttribute("currentPage", safePage);
        return "products";
    }

    @GetMapping("/products/new")
    public String showAddProductForm(Model model) {
        if (!model.containsAttribute("productForm")) {
            ProductFormDto dto = new ProductFormDto();
            dto.setProductCode(productService.generateNextProductCode());
            model.addAttribute("productForm", dto);
        }
        populateFormLookups(model);
        return "add-product";
    }

    @PostMapping("/products/save")
    public String saveProduct(@Valid @ModelAttribute("productForm") ProductFormDto productForm,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateFormLookups(model);
            return "add-product";
        }

        try {
            Product saved = productService.createProduct(productForm);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Product '" + saved.getName() + "' (" + saved.getProductCode() + ") added successfully.");
            return "redirect:/products";
        } catch (InventoryException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            populateFormLookups(model);
            return "add-product";
        }
    }

    @GetMapping("/products/edit/{id}")
    public String showEditProductForm(@PathVariable("id") Long id, Model model) {
        ProductFormDto formDto = productService.getProductFormById(id);
        model.addAttribute("productForm", formDto);
        populateFormLookups(model);
        return "edit-product";
    }

    @PostMapping("/products/update/{id}")
    public String updateProduct(@PathVariable("id") Long id,
                                @Valid @ModelAttribute("productForm") ProductFormDto productForm,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        productForm.setId(id);
        if (bindingResult.hasErrors()) {
            populateFormLookups(model);
            return "edit-product";
        }

        try {
            Product updated = productService.updateProduct(id, productForm);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Product '" + updated.getName() + "' updated successfully.");
            return "redirect:/products";
        } catch (InventoryException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            populateFormLookups(model);
            return "edit-product";
        }
    }

    @PostMapping("/products/delete/{id}")
    public String deleteProduct(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            Product product = productService.getProductById(id);
            productService.deleteProduct(id);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Product '" + product.getName() + "' deleted successfully.");
        } catch (InventoryException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/products";
    }

    @GetMapping("/api/products/{id}")
    @ResponseBody
    public ProductDetailDto getProductDetailsJson(@PathVariable("id") Long id) {
        return productService.getProductDetails(id);
    }

    private void populateFormLookups(Model model) {
        model.addAttribute("suppliers", supplierService.getAllSuppliers());
        model.addAttribute("existingCategories", productService.getAllCategories());
    }
}
