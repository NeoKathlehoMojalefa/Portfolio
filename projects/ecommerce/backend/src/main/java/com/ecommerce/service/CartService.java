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
public class CartService {
    private final CartItemRepository cartRepo;
    private final ProductRepository productRepo;
    private final UserRepository userRepo;

    public Map<String,Object> getCart(Long userId) {
        List<CartItem> items = cartRepo.findByUserId(userId);
        return buildResponse(items);
    }

    @Transactional
    public Map<String,Object> addToCart(Long userId, Long productId, Integer quantity) {
        Product p = productRepo.findById(productId).orElseThrow(() -> new RuntimeException("Product not found"));
        if (p.getStock() < quantity) throw new RuntimeException("Insufficient stock");
        CartItem item = cartRepo.findByUserIdAndProductId(userId, productId)
                .orElseGet(() -> CartItem.builder().user(userRepo.getReferenceById(userId)).product(p).quantity(0).build());
        item.setQuantity(item.getQuantity() + quantity);
        cartRepo.save(item);
        return getCart(userId);
    }

    @Transactional
    public Map<String,Object> updateItem(Long userId, Long itemId, Integer quantity) {
        CartItem item = cartRepo.findById(itemId)
                .filter(i -> i.getUser().getId().equals(userId))
                .orElseThrow(() -> new RuntimeException("Cart item not found"));
        if (quantity <= 0) { cartRepo.delete(item); } else { item.setQuantity(quantity); cartRepo.save(item); }
        return getCart(userId);
    }

    @Transactional
    public Map<String,Object> removeItem(Long userId, Long itemId) {
        CartItem item = cartRepo.findById(itemId)
                .filter(i -> i.getUser().getId().equals(userId))
                .orElseThrow(() -> new RuntimeException("Cart item not found"));
        cartRepo.delete(item);
        return getCart(userId);
    }

    @Transactional
    public void clearCart(Long userId) { cartRepo.deleteByUserId(userId); }

    private Map<String,Object> buildResponse(List<CartItem> items) {
        List<Map<String,Object>> mapped = items.stream().map(i -> {
            BigDecimal sub = i.getProduct().getPrice().multiply(BigDecimal.valueOf(i.getQuantity()));
            return Map.<String,Object>of(
                "id", i.getId(), "productId", i.getProduct().getId(),
                "productName", i.getProduct().getName(), "imageUrl", i.getProduct().getImageUrl() != null ? i.getProduct().getImageUrl() : "",
                "unitPrice", i.getProduct().getPrice(), "quantity", i.getQuantity(), "subtotal", sub);
        }).collect(Collectors.toList());
        BigDecimal total = mapped.stream().map(m -> (BigDecimal)m.get("subtotal")).reduce(BigDecimal.ZERO, BigDecimal::add);
        return Map.of("items", mapped, "total", total, "itemCount", mapped.size());
    }
}
