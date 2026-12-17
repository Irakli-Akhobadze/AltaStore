package com.example.altastore.service;
import com.example.altastore.entity.*;
import com.example.altastore.repository.ProductRepository;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class ProductService {
    private final ProductRepository products;
    public ProductService(ProductRepository products) { this.products = products; }
    public Product getProduct(Long id) {
        return products.findById(id)
                .filter(p -> Boolean.TRUE.equals(p.getIsActive()))
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND));
    }

    public List<Product> getProducts(String search, Long categoryId) {
        List<Product> result = new ArrayList<>();
        for (Product p : products.findByIsActiveTrue()) {
            if (search != null && !p.getProductName().toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT))) continue;
            Category c = p.getCategory();
            Set<Long> visited = new HashSet<>();
            while (c != null && visited.add(c.getCategoryId())) {
                if (Objects.equals(c.getCategoryId(), categoryId)) break;
                c = c.getParentCategory();
            }
            if (categoryId == null || (c != null && Objects.equals(c.getCategoryId(), categoryId))) result.add(p);
        }
        return result;
    }
}
