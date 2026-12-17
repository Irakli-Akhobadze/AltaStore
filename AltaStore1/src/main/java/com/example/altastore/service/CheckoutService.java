package com.example.altastore.service;
import com.example.altastore.entity.*;
import com.example.altastore.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;

@Service
public class CheckoutService {
    private final UserRepository users;
    private final ProductRepository products;
    private final OrderRepository orders;
    private final OrderItemRepository items;
    public CheckoutService(UserRepository users, ProductRepository products, OrderRepository orders, OrderItemRepository items) {
        this.users=users; this.products=products; this.orders=orders; this.items=items;
    }
    @Transactional
    public void buy(Long userId, Map<Long,Integer> cart) {
        if (cart.isEmpty()) throw new IllegalArgumentException("კალათა ცარიელია.");
        User user=users.findLockedByUserId(userId).orElseThrow();
        if (!Boolean.TRUE.equals(user.getIsActive())) throw new IllegalArgumentException("ანგარიში გაუქმებულია.");
        BigDecimal total=BigDecimal.ZERO;
        List<OrderItem> orderItems=new ArrayList<>();
        for (Long id : new TreeSet<>(cart.keySet())) {
            Product p=products.findLockedByProductId(id).orElseThrow(() -> new IllegalArgumentException("პროდუქტი აღარ არსებობს."));
            int quantity=cart.get(id);
            if (!Boolean.TRUE.equals(p.getIsActive()) || quantity<=0 || p.getStockQuantity()==null || p.getStockQuantity()<quantity)
                throw new IllegalArgumentException("პროდუქტი მიუწვდომელია ან მარაგი არასაკმარისია: "+p.getProductName());
            if (p.getCurrentPrice().signum()<0) throw new IllegalArgumentException("არასწორი ფასი.");
            total=total.add(p.getCurrentPrice().multiply(BigDecimal.valueOf(quantity)));
            OrderItem item=new OrderItem(); item.setProduct(p); item.setQuantity(quantity); item.setUnitPrice(p.getCurrentPrice());
            orderItems.add(item);
        }
        if (user.getBalance().compareTo(total)<0) throw new IllegalArgumentException("ბალანსი არასაკმარისია.");
        Order order=new Order(); order.setUser(user); order.setTotalAmount(total); order.setOrderStatus("PAID");
        orders.save(order);
        for (OrderItem item : orderItems) {
            Product p=item.getProduct(); p.setStockQuantity(p.getStockQuantity()-item.getQuantity());
            item.setOrder(order); items.save(item);
        }
        user.setBalance(user.getBalance().subtract(total));
    }
}
