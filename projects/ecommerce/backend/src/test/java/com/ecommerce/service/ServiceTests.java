package com.ecommerce.service;

import com.ecommerce.model.*;
import com.ecommerce.repository.*;
import com.ecommerce.security.JwtUtil;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EcommerceAuthServiceTest {

    @Mock UserRepository userRepo;
    @Mock PasswordEncoder encoder;
    @Mock AuthenticationManager authManager;
    @Mock JwtUtil jwtUtil;
    @InjectMocks AuthService authService;

    @Test @DisplayName("Register - new user returns token")
    void register_success() {
        when(userRepo.existsByEmail(any())).thenReturn(false);
        when(encoder.encode("pass")).thenReturn("hashed");
        User saved = User.builder().id(1L).name("John").email("john@shop.com").password("hashed").role(User.Role.USER).build();
        when(userRepo.save(any())).thenReturn(saved);
        when(jwtUtil.generate(any())).thenReturn("token123");
        Map<String,Object> r = authService.register("John","john@shop.com","pass");
        assertThat(r.get("token")).isEqualTo("token123");
        assertThat(r.get("role")).isEqualTo("USER");
    }

    @Test @DisplayName("Register - duplicate email throws")
    void register_duplicate() {
        when(userRepo.existsByEmail("taken@shop.com")).thenReturn(true);
        assertThatThrownBy(() -> authService.register("A","taken@shop.com","p"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock ProductRepository productRepo;
    @InjectMocks ProductService productService;

    @Test @DisplayName("getAll - no filters returns everything")
    void getAll_noFilters() {
        List<Product> products = List.of(
            Product.builder().id(1L).name("Headphones").price(new BigDecimal("1665.00")).stock(50).build(),
            Product.builder().id(2L).name("Keyboard").price(new BigDecimal("2405.00")).stock(30).build()
        );
        when(productRepo.findAll()).thenReturn(products);
        assertThat(productService.getAll(null, null)).hasSize(2);
    }

    @Test @DisplayName("getAll - category filter applied")
    void getAll_withCategory() {
        List<Product> electronics = List.of(Product.builder().id(1L).name("Watch").category("Electronics").build());
        when(productRepo.findByCategory("Electronics")).thenReturn(electronics);
        assertThat(productService.getAll("Electronics", null)).hasSize(1);
    }

    @Test @DisplayName("getById - throws when not found")
    void getById_notFound() {
        when(productRepo.findById(999L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> productService.getById(999L)).isInstanceOf(RuntimeException.class);
    }

    @Test @DisplayName("create - saves and returns product")
    void create_success() {
        Product p = Product.builder().name("Lamp").price(new BigDecimal("648.00")).stock(100).build();
        when(productRepo.save(p)).thenReturn(p);
        assertThat(productService.create(p).getName()).isEqualTo("Lamp");
    }
}

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock CartItemRepository cartRepo;
    @Mock ProductRepository productRepo;
    @Mock UserRepository userRepo;
    @InjectMocks CartService cartService;

    @Test @DisplayName("addToCart - insufficient stock throws")
    void addToCart_insufficientStock() {
        Product p = Product.builder().id(1L).name("Watch").stock(2).price(BigDecimal.TEN).build();
        when(productRepo.findById(1L)).thenReturn(Optional.of(p));
        assertThatThrownBy(() -> cartService.addToCart(1L, 1L, 5))
                .isInstanceOf(RuntimeException.class).hasMessageContaining("Insufficient stock");
    }

    @Test @DisplayName("getCart - empty cart returns zero total")
    void getCart_empty() {
        when(cartRepo.findByUserId(1L)).thenReturn(Collections.emptyList());
        Map<String,Object> cart = cartService.getCart(1L);
        assertThat(cart.get("itemCount")).isEqualTo(0);
        assertThat(cart.get("total")).isEqualTo(BigDecimal.ZERO);
    }
}
