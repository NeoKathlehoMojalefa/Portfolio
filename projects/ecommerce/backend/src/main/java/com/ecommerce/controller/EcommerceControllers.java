package com.ecommerce.controller;

import com.ecommerce.model.Product;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.*;

@RestController @RequestMapping("/api/auth") @RequiredArgsConstructor
class AuthController {
    private final AuthService authService;
    @PostMapping("/register") public ResponseEntity<?> register(@RequestBody Map<String,String> b) { return ResponseEntity.ok(authService.register(b.get("name"), b.get("email"), b.get("password"))); }
    @PostMapping("/login")    public ResponseEntity<?> login(@RequestBody Map<String,String> b)    { return ResponseEntity.ok(authService.login(b.get("email"), b.get("password"))); }
}

@RestController @RequestMapping("/api/products") @RequiredArgsConstructor
class ProductController {
    private final ProductService productService;
    @GetMapping               public ResponseEntity<?> getAll(@RequestParam(required=false) String category, @RequestParam(required=false) String search) { return ResponseEntity.ok(productService.getAll(category, search)); }
    @GetMapping("/{id}")      public ResponseEntity<?> getOne(@PathVariable Long id) { return ResponseEntity.ok(productService.getById(id)); }
    @PostMapping              public ResponseEntity<?> create(@RequestBody Map<String,Object> b) {
        Product p = Product.builder().name((String)b.get("name")).description((String)b.get("description"))
                .price(new BigDecimal(b.get("price").toString())).stock((Integer)b.get("stock"))
                .category((String)b.get("category")).imageUrl((String)b.get("imageUrl")).build();
        return ResponseEntity.ok(productService.create(p));
    }
    @PutMapping("/{id}")      public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Product body) { return ResponseEntity.ok(productService.update(id, body)); }
    @DeleteMapping("/{id}")   public ResponseEntity<Void> delete(@PathVariable Long id) { productService.delete(id); return ResponseEntity.noContent().build(); }
}

@RestController @RequestMapping("/api/cart") @RequiredArgsConstructor
class CartController {
    private final CartService cartService;
    private final UserRepository userRepo;
    @GetMapping               public ResponseEntity<?> getCart(@AuthenticationPrincipal UserDetails ud) { return ResponseEntity.ok(cartService.getCart(uid(ud))); }
    @PostMapping              public ResponseEntity<?> add(@AuthenticationPrincipal UserDetails ud, @RequestBody Map<String,Object> b) { return ResponseEntity.ok(cartService.addToCart(uid(ud), toLong(b.get("productId")), (Integer)b.get("quantity"))); }
    @PutMapping("/{id}")      public ResponseEntity<?> update(@AuthenticationPrincipal UserDetails ud, @PathVariable Long id, @RequestBody Map<String,Integer> b) { return ResponseEntity.ok(cartService.updateItem(uid(ud), id, b.get("quantity"))); }
    @DeleteMapping("/{id}")   public ResponseEntity<?> remove(@AuthenticationPrincipal UserDetails ud, @PathVariable Long id) { return ResponseEntity.ok(cartService.removeItem(uid(ud), id)); }
    @DeleteMapping            public ResponseEntity<Void> clear(@AuthenticationPrincipal UserDetails ud) { cartService.clearCart(uid(ud)); return ResponseEntity.noContent().build(); }
    private Long uid(UserDetails ud) { return userRepo.findByEmail(ud.getUsername()).orElseThrow().getId(); }
    private Long toLong(Object o) { return ((Number)o).longValue(); }
}

@RestController @RequestMapping("/api/orders") @RequiredArgsConstructor
class OrderController {
    private final OrderService orderService;
    private final UserRepository userRepo;
    @GetMapping               public ResponseEntity<?> getAll(@AuthenticationPrincipal UserDetails ud) { return ResponseEntity.ok(orderService.getOrders(uid(ud))); }
    @GetMapping("/{id}")      public ResponseEntity<?> getOne(@AuthenticationPrincipal UserDetails ud, @PathVariable Long id) { return ResponseEntity.ok(orderService.getOrder(uid(ud), id)); }
    @PostMapping("/checkout") public ResponseEntity<?> checkout(@AuthenticationPrincipal UserDetails ud, @RequestBody Map<String,String> b) { return ResponseEntity.ok(orderService.checkout(uid(ud), b.get("shippingAddress"))); }
    private Long uid(UserDetails ud) { return userRepo.findByEmail(ud.getUsername()).orElseThrow().getId(); }
}
