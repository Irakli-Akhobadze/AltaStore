package com.example.altastore.controller;

import com.example.altastore.entity.Product;
import com.example.altastore.repository.ProductRepository;
import com.example.altastore.service.CartService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@Controller
public class CartController {

    private final CartService cartService;
    private final ProductRepository productRepository;
    private final com.example.altastore.service.CheckoutService checkoutService;
    private final com.example.altastore.repository.UserRepository users;

    public CartController(CartService cartService, ProductRepository productRepository, com.example.altastore.service.CheckoutService checkoutService, com.example.altastore.repository.UserRepository users) {
        this.cartService = cartService;
        this.productRepository = productRepository;
        this.checkoutService = checkoutService;
        this.users = users;
    }

    @PostMapping("/cart/add/{id}")
    public String addToCart(
            @PathVariable Long id,
            HttpServletRequest request,
            HttpServletResponse response, org.springframework.web.servlet.mvc.support.RedirectAttributes flash
    ) {
        Product product = productRepository.findById(id).orElseThrow();
        Map<Long, Integer> cart = cartService.readCart(request);
        if (!Boolean.TRUE.equals(product.getIsActive()) || product.getStockQuantity()==null || cart.getOrDefault(id,0)>=product.getStockQuantity()) {
            flash.addFlashAttribute("error","მარაგი არასაკმარისია."); return "redirect:/cart";
        }
        cart.put(id, cart.getOrDefault(id, 0) + 1);

        Cookie cookie = new Cookie("altastore_cart", cartService.createCartCookie(cart));
        cookie.setPath("/");
        cookie.setMaxAge(7 * 24 * 60 * 60);
        cookie.setHttpOnly(true);
        response.addCookie(cookie);

        return "redirect:/cart";
    }

    @PostMapping("/cart/decrease/{id}")
    public String decrease(@PathVariable Long id, HttpServletRequest request, HttpServletResponse response) {
        Map<Long, Integer> cart = cartService.readCart(request);
        int quantity = cart.getOrDefault(id, 0);
        if (quantity <= 1) {
            cart.remove(id);
        } else {
            cart.put(id, quantity - 1);
        }
        Cookie cookie = new Cookie("altastore_cart", cartService.createCartCookie(cart));
        cookie.setPath("/");
        cookie.setMaxAge(7 * 24 * 60 * 60);
        cookie.setHttpOnly(true);
        response.addCookie(cookie);
        return "redirect:/cart";
    }

    @GetMapping("/cart")
    public String cart(HttpServletRequest request, Model model, HttpSession session) {
        Long userId=(Long)session.getAttribute("userId");
        if (userId!=null) users.findById(userId).ifPresent(u -> model.addAttribute("balance",u.getBalance()));
        Map<Long, Integer> cart = cartService.readCart(request);
        var products = cartService.getCartProducts(cart);
        BigDecimal total = BigDecimal.ZERO;

        for (Product product : products) {
            total = total.add(product.getCurrentPrice()
                    .multiply(BigDecimal.valueOf(cart.get(product.getProductId()))));
        }

        model.addAttribute("products", products);
        model.addAttribute("quantities", cart);
        model.addAttribute("total", total);
        return "cart";
    }

    @PostMapping("/cart/delete/{id}")
    public String removeFromCart(
            @PathVariable Long id,
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        Map<Long, Integer> cart = cartService.readCart(request);
        cart.remove(id);

        Cookie cookie = new Cookie("altastore_cart", cartService.createCartCookie(cart));
        cookie.setPath("/");
        cookie.setMaxAge(7 * 24 * 60 * 60);
        cookie.setHttpOnly(true);
        response.addCookie(cookie);

        return "redirect:/cart";
    }

    @PostMapping("/checkout")
    public String checkout(HttpSession session, HttpServletRequest request, HttpServletResponse response,
            org.springframework.web.servlet.mvc.support.RedirectAttributes flash) {
        Long userId=(Long)session.getAttribute("userId");
        if (userId==null) return "redirect:/login";
        try {
            checkoutService.buy(userId, cartService.readCart(request));
            Cookie cookie=new Cookie("altastore_cart",""); cookie.setPath("/"); cookie.setMaxAge(0); cookie.setHttpOnly(true); response.addCookie(cookie);
            flash.addFlashAttribute("success","შეძენა წარმატებით დასრულდა!");
        } catch (IllegalArgumentException e) { flash.addFlashAttribute("error",e.getMessage()); }
        return "redirect:/cart";
    }
}
