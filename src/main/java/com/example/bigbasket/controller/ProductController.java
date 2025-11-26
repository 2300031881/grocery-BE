package com.example.bigbasket.controller;

import com.example.bigbasket.model.Product;
import com.example.bigbasket.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class ProductController {

    @Autowired
    private ProductRepository productRepository;

    @GetMapping("/products")
    public List<Product> getProducts(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice) {

        List<Product> all = productRepository.findAll();

        return all.stream()
                .filter(p -> category == null || category.isBlank() || "all".equalsIgnoreCase(category)
                        || category.equalsIgnoreCase(p.getCategory()))
                .filter(p -> minPrice == null || p.getPrice() >= minPrice)
                .filter(p -> maxPrice == null || p.getPrice() <= maxPrice)
                .collect(Collectors.toList());
    }

    @GetMapping("/products/{id}")
    public Product getProduct(@PathVariable Long id) {
        return productRepository.findById(id).orElseThrow();
    }

    @GetMapping("/products/search")
    public List<Product> searchProducts(
            @RequestParam String query,
            @RequestParam(required = false) String category) {

        List<Product> matches = productRepository.findByNameContainingIgnoreCase(query);

        return matches.stream()
                .filter(p -> category == null || category.isBlank()
                        || category.equalsIgnoreCase(p.getCategory()))
                .collect(Collectors.toList());
    }

    @GetMapping("/categories")
    public List<Map<String, String>> getCategories() {
        List<Product> products = productRepository.findAll();

        Set<String> distinctCats = products.stream()
                .map(Product::getCategory)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        List<Map<String, String>> result = new ArrayList<>();
        for (String cat : distinctCats) {
            Map<String, String> c = new HashMap<>();
            c.put("id", cat);
            c.put("name", cat.replace("-", " "));
            result.add(c);
        }
        return result;
    }

    @GetMapping("/categories/{categoryId}/products")
    public List<Product> getProductsByCategory(@PathVariable String categoryId) {
        return productRepository.findByCategory(categoryId);
    }
}

