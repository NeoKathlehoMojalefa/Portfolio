package com.ecommerce.service;

import com.ecommerce.model.Product;
import com.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;

@Service @RequiredArgsConstructor
public class ProductService {
    private final ProductRepository repo;

    public List<Product> getAll(String category, String search) {
        if (search != null && !search.isBlank()) return repo.findByNameContainingIgnoreCase(search);
        if (category != null && !category.isBlank()) return repo.findByCategory(category);
        return repo.findAll();
    }
    public Product getById(Long id) { return repo.findById(id).orElseThrow(() -> new RuntimeException("Product not found")); }
    public Product create(Product p) { return repo.save(p); }
    public Product update(Long id, Product data) {
        Product p = getById(id);
        if (data.getName() != null)        p.setName(data.getName());
        if (data.getDescription() != null) p.setDescription(data.getDescription());
        if (data.getPrice() != null)       p.setPrice(data.getPrice());
        if (data.getStock() != null)       p.setStock(data.getStock());
        if (data.getCategory() != null)    p.setCategory(data.getCategory());
        if (data.getImageUrl() != null)    p.setImageUrl(data.getImageUrl());
        return repo.save(p);
    }
    public void delete(Long id) { getById(id); repo.deleteById(id); }
}
