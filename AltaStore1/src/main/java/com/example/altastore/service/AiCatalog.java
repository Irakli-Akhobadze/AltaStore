package com.example.altastore.service;
import com.example.altastore.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service
public class AiCatalog {
    private final ProductRepository products;
    public AiCatalog(ProductRepository products) { this.products = products; }
    @Transactional(readOnly = true)
    public List<Map<String,Object>> snapshot() {
        return products.findByIsActiveTrue().stream().map(p -> {
            Map<String,Object> row = new LinkedHashMap<>();
            row.put("id", p.getProductId()); row.put("name", p.getProductName());
            row.put("description", p.getDescription()); row.put("model", p.getModelNumber());
            row.put("priceUSD", p.getCurrentPrice()); row.put("stock", p.getStockQuantity());
            row.put("brand", p.getBrand()==null ? null : p.getBrand().getBrandName());
            row.put("category", p.getCategory()==null ? null : p.getCategory().getCategoryName());
            row.put("url", "/products/"+p.getProductId()); return row;
        }).toList();
    }
}
