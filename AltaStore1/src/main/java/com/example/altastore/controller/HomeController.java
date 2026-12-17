package com.example.altastore.controller;

import com.example.altastore.repository.CategoryRepository;
import com.example.altastore.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    private final ProductService productService;
    private final CategoryRepository categoryRepository;

    public HomeController(ProductService productService, CategoryRepository categoryRepository) {
        this.productService = productService;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping("/products/{id}")
    public String details(@org.springframework.web.bind.annotation.PathVariable Long id, Model model) {
        var product = productService.getProduct(id);
        model.addAttribute("product", product);
        return "product-details";
    }

    @GetMapping("/")
    public String home(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "1") int page,
            Model model) 
    
    {
        com.example.altastore.service.ProductPages.addToModel(productService.getProducts(search, categoryId), page, model);
        model.addAttribute("categories", com.example.altastore.service.CategoryBuilder.buildOptions(categoryRepository.findByIsActiveTrue()));
        model.addAttribute("search", search);
        model.addAttribute("categoryId", categoryId);
        return "index";
    }
}
