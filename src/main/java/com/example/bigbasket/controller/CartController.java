package com.example.bigbasket.controller;

import com.example.bigbasket.model.*;
import com.example.bigbasket.repository.CartItemRepository;
import com.example.bigbasket.repository.CartRepository;
import com.example.bigbasket.repository.ProductRepository;
import com.example.bigbasket.service.CurrentUserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin
public class CartController {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CurrentUserService currentUserService;

    @GetMapping
    public Cart getCart(HttpServletRequest request) {
        User user = currentUserService.getCurrentUser(request);
        return cartRepository.findByUser(user)
                .orElseGet(() -> {
                    Cart c = new Cart();
                    c.setUser(user);
                    return cartRepository.save(c);
                });
    }

    @PostMapping("/items")
    public Cart addToCart(@RequestBody AddCartItemRequest body,
                          HttpServletRequest request) {

        User user = currentUserService.getCurrentUser(request);
        Cart cart = cartRepository.findByUser(user)
                .orElseGet(() -> {
                    Cart c = new Cart();
                    c.setUser(user);
                    return cartRepository.save(c);
                });

        Product product = productRepository.findById(body.productId).orElseThrow();

        Optional<CartItem> existing = cart.getItems().stream()
                .filter(ci -> ci.getProduct().getId().equals(product.getId()))
                .findFirst();

        if (existing.isPresent()) {
            CartItem item = existing.get();
            item.setQuantity(item.getQuantity() + body.quantity);
        } else {
            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setProduct(product);
            newItem.setQuantity(body.quantity);
            cart.getItems().add(newItem);
        }

        return cartRepository.save(cart);
    }

    @PutMapping("/items/{itemId}")
    public Cart updateCartItem(@PathVariable Long itemId,
                               @RequestBody UpdateCartItemRequest body,
                               HttpServletRequest request) {
        User user = currentUserService.getCurrentUser(request);
        Cart cart = cartRepository.findByUser(user).orElseThrow();

        CartItem item = cartItemRepository.findById(itemId).orElseThrow();
        if (!item.getCart().getId().equals(cart.getId())) {
            throw new RuntimeException("Item not in user's cart");
        }

        item.setQuantity(body.quantity);
        cartItemRepository.save(item);

        return cartRepository.findById(cart.getId()).orElseThrow();
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<?> removeItem(@PathVariable Long itemId,
                                        HttpServletRequest request) {
        User user = currentUserService.getCurrentUser(request);
        Cart cart = cartRepository.findByUser(user).orElseThrow();

        CartItem item = cartItemRepository.findById(itemId).orElseThrow();
        if (!item.getCart().getId().equals(cart.getId())) {
            throw new RuntimeException("Item not in user's cart");
        }

        cart.getItems().remove(item);
        cartItemRepository.delete(item);

        return ResponseEntity.ok().build();
    }

    @DeleteMapping
    public ResponseEntity<?> clearCart(HttpServletRequest request) {
        User user = currentUserService.getCurrentUser(request);
        Cart cart = cartRepository.findByUser(user).orElseThrow();
        cart.getItems().clear();
        cartRepository.save(cart);
        return ResponseEntity.ok().build();
    }

    public static class AddCartItemRequest {
        public Long productId;
        public Integer quantity = 1;
    }

    public static class UpdateCartItemRequest {
        public Integer quantity;
    }
}

