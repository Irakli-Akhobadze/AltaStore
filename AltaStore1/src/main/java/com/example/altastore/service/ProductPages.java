package com.example.altastore.service;

import com.example.altastore.entity.Product;
import org.springframework.ui.Model;
import java.util.List;

public class ProductPages {
    public static void addToModel(List<Product> products, int page, Model model) {
        products = new java.util.ArrayList<>(products);
        products.sort(java.util.Comparator.comparing(Product::getProductId));
        int pageSize = 12;
        int totalPages = Math.max(1, (products.size() + pageSize - 1) / pageSize);
        page = Math.max(1, Math.min(page, totalPages));
        int start = (page - 1) * pageSize;
        model.addAttribute("products", products.subList(start, Math.min(start + pageSize, products.size())));
        model.addAttribute("page", page);
        model.addAttribute("totalPages", totalPages);
    }
}
