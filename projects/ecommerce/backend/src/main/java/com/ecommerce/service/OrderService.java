package com.ecommerce.service;

import com.ecommerce.model.*;
import com.ecommerce.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service @RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepo;
    private final CartItemRepository cartRepo;
    private final ProductRepository productRepo;
    private final UserRepository userRepo;

    public List<Map<String,Object>> getOrders(Long userId) {
        return orderRepo.findByUserIdOrderByCreatedAtDesc(userId).stream().map(this::toMap).collect(Collectors.toList());
    }

    public Map<String,Object> getOrder(Long userId, Long orderId) {
        return toMap(orderRepo.findByIdAndUserId(orderId, userId).orElseThrow(() -> new RuntimeException("Order not found")));
    }

    @Transactional
    public Map<String,Object> checkout(Long userId, String shippingAddress) {
        List<CartItem> cart = cartRepo.findByUserId(userId);
        if (cart.isEmpty()) throw new RuntimeException("Cart is empty");

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem ci : cart) {
            if (ci.getProduct().getStock() < ci.getQuantity())
                throw new RuntimeException("Insufficient stock for: " + ci.getProduct().getName());
            total = total.add(ci.getProduct().getPrice().multiply(BigDecimal.valueOf(ci.getQuantity())));
        }

        Order order = Order.builder().user(userRepo.getReferenceById(userId))
                .totalAmount(total).shippingAddress(shippingAddress).status(Order.Status.CONFIRMED).build();

        List<OrderItem> items = cart.stream().map(ci -> {
            ci.getProduct().setStock(ci.getProduct().getStock() - ci.getQuantity());
            productRepo.save(ci.getProduct());
            return OrderItem.builder().order(order).product(ci.getProduct())
                    .quantity(ci.getQuantity()).unitPrice(ci.getProduct().getPrice()).build();
        }).collect(Collectors.toList());
        order.setItems(items);
        orderRepo.save(order);
        cartRepo.deleteByUserId(userId);
        return toMap(order);
    }

    private Map<String,Object> toMap(Order o) {
        List<Map<String,Object>> items = o.getItems().stream().map(i -> {
            BigDecimal sub = i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity()));
            return Map.<String,Object>of("productId", i.getProduct().getId(),
                "productName", i.getProduct().getName(), "quantity", i.getQuantity(),
                "unitPrice", i.getUnitPrice(), "subtotal", sub);
        }).collect(Collectors.toList());
        return Map.of("id", o.getId(), "items", items, "totalAmount", o.getTotalAmount(),
                "status", o.getStatus().name(), "shippingAddress", o.getShippingAddress() != null ? o.getShippingAddress() : "",
                "createdAt", o.getCreatedAt().toString());
    }
}
