package com.example.altastore.service;

import com.example.altastore.entity.Product;
import com.example.altastore.repository.ProductRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class CartService {

    private final ProductRepository productRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public CartService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Map<Long, Integer> readCart(HttpServletRequest request) {
        if (request.getCookies() == null) {
            return new LinkedHashMap<>();
        }

        for (Cookie cookie : request.getCookies()) {
            if (cookie.getName().equals("altastore_cart")) {
                try {
                    String json = URLDecoder.decode(cookie.getValue(), StandardCharsets.UTF_8);
                    Map<Long,Integer> cart = objectMapper.readValue(json, new TypeReference<Map<Long,Integer>>() {});
                    cart.entrySet().removeIf(e -> e.getKey()==null || e.getValue()==null || e.getValue()<=0);
                    return cart;
                } catch (Exception ignored) {
                    return new LinkedHashMap<>();
                }
            }
        }

        return new LinkedHashMap<>();
    }

    public String createCartCookie(Map<Long, Integer> cart) {
        try {
            String json = objectMapper.writeValueAsString(cart);
            return URLEncoder.encode(json, StandardCharsets.UTF_8);
        } catch (Exception exception) {
            throw new IllegalStateException("კალათის შენახვა ვერ მოხერხდა.");
        }
    }

    public List<Product> getCartProducts(Map<Long, Integer> cart) {
        List<Product> products = new ArrayList<>();

        for (Long productId : cart.keySet()) {
            productRepository.findById(productId).ifPresent(products::add);
        }

        return products;
    }
}
