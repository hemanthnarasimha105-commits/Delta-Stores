package com.mvc.mystore.controller;

import com.mvc.mystore.model.Product;
import com.mvc.mystore.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Controller
public class ProductController {

    @Autowired
    private ProductService service;

    private static final String UPLOAD_DIR = "uploads"; // Folder for storing images

    // Home page → List of products
    @GetMapping({"/", "/list"})
    public String listProducts(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        List<Product> products = service.search(keyword);
        model.addAttribute("products", products);
        model.addAttribute("keyword", keyword);
        return "index";
    }

    // Show Add Product Form
    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("product", new Product());
        return "add-product";
    }

    // Save or Update Product
    @PostMapping("/save")
    public String saveProduct(@ModelAttribute Product product,
                              @RequestParam(name = "imageFile", required = false) MultipartFile imageFile,
                              RedirectAttributes redirect) {

        // Set createdAt only if new product
        if (product.getCreatedAt() == null) {
            product.setCreatedAt(LocalDate.now());
        }

        // Handle image upload logic
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                Path uploadPath = Paths.get(UPLOAD_DIR);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                String fileName = UUID.randomUUID().toString() + "_" + imageFile.getOriginalFilename();
                Path filePath = uploadPath.resolve(fileName);
                Files.copy(imageFile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                product.setImageUrl("/uploads/" + fileName);
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            // Preserve old image if editing and no new image uploaded
            if (product.getId() != null) {
                Product existing = service.getById(product.getId());
                if (existing != null && existing.getImageUrl() != null) {
                    product.setImageUrl(existing.getImageUrl());
                }
            }
        }

        // Save or update product
        service.save(product);
        redirect.addFlashAttribute("success", "Product saved successfully.");
        return "redirect:/list";
    }

    // Edit Product
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        Product p = service.getById(id);
        model.addAttribute("product", p != null ? p : new Product());
        return "add-product";
    }

    // Delete Product
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        service.delete(id);
        redirect.addFlashAttribute("success", "Product deleted successfully.");
        return "redirect:/list";
    }

    // About Page
    @GetMapping("/about")
    public String about() {
        return "about";
    }

    // Contact Page (GET)
    @GetMapping("/contact")
    public String contact() {
        return "contact";
    }

    // Contact Page (POST)
    @PostMapping("/contact")
    public String handleContact(@RequestParam String name,
                                @RequestParam String email,
                                @RequestParam String message,
                                Model model) {
        model.addAttribute("msg", "Thanks " + name + ", we received your message.");
        return "contact";
    }
}
